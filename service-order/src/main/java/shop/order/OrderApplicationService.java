package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.util.DigestUtils;
import java.util.*;
import java.util.function.Supplier;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;

@Service @RequiredArgsConstructor @Slf4j
public class OrderApplicationService {
    private final OrderStore store;
    private final ProductClient products;
    private final UserClient users;
    private final Environment env;
    public record Checkout(long addressId,List<Item> items,boolean interrupt){}
    public int limit(){return env.getProperty("checkout.maxItems",Integer.class,40);}
    public int expiry(){return Math.max(1,env.getProperty("checkout.expirySeconds",Integer.class,1800));}
    <T> T call(String order,String target,Supplier<T> request){
        long start=System.nanoTime();boolean success=false;
        try{T data=request.get();success=true;return data;}
        finally{log.info("order={} trace={} caller=order callee={} durationMs={} outcome={}",order,trace.get(),target,(System.nanoTime()-start)/1000000,success?"OK":"ERROR");}
    }
    @SentinelResource(value="order:checkout",blockHandler="blocked",fallback="fallback",exceptionsToIgnore={Problem.class})
    public Result placeOrder(String key,Checkout request){
        field(key,100);
        require(request.items()!=null&&!request.items().isEmpty()&&request.items().stream().allMatch(i->i!=null&&i.quantity()>0),400,400);
        long owner=uid();
        String digest;
        try{digest=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(json(request).getBytes(StandardCharsets.UTF_8)));}
        catch(java.security.NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
        var existing=store.existing(owner,key);
        if(existing!=null)return replay(owner,digest,existing);
        require(request.items().stream().mapToLong(Item::quantity).sum()<=limit(),400,400);
        String order=id();
        try{store.begin(order,owner,key,digest);}
        catch(org.springframework.dao.DuplicateKeyException race){return replay(owner,digest,store.existing(owner,key));}
        try{
            Person person=call(order,"service-user",()->users.verify(request.addressId()));
            Hold hold=call(order,"service-product",()->products.reserve(order,request.items()));
            require(hold.state().equals("HELD"),409,4103);
            if(request.interrupt()&&env.acceptsProfiles(Profiles.of("demo"))){
                log.warn("Demo interruption after reservation order={} trace={}",order,trace.get());
                throw new Problem(503,5105);
            }
            store.complete(order,person,hold.items(),expiry());
        }catch(feign.FeignException ex){
            if(ex.status()>=400&&ex.status()<500){
                int code=ex.status();
                try{code=JSON.readTree(ex.contentUTF8()).path("code").asInt(code);}catch(Exception ignored){}
                store.fail(order,code);
                throw new Problem(ex.status(),code);
            }
            throw ex;
        }
        return ok(store.one(order,owner));
    }
    Result replay(long owner,String digest,OrderStore.Existing prior){
        require(prior.digest().equals(digest),409,4102);
        require(!prior.status().equals("PENDING"),409,4104);
        if(prior.status().equals("FAILED")){
            int c=prior.error();throw new Problem(c==4101?409:c==5105?503:c,c);
        }
        return ok(store.one(prior.orderId(),owner));
    }
    public Result blocked(String key,Checkout c,BlockException e){throw new Problem(429,429);}
    public Result fallback(String key,Checkout c,Throwable e){throw new Problem(503,503);}
    public Result change(String order,long owner,String from,String to){
        store.transition(order,owner,from,to);
        if(to.equals("CANCELLED"))release(order);
        return ok(store.one(order,owner));
    }
    private void release(String order){
        try{
            Hold before=products.status(order);
            Hold after=products.release(order);
            if(after.state().equals("RELEASED")){
                store.jdbc().update("update purchases set recovery=false where id=?",order);
                log.info("Reconciled order={} {} -> RELEASED",order,before.state());
            }
        }catch(Exception unavailable){log.warn("Release pending for {}",order);}
    }
    @Scheduled(fixedDelay=1500,initialDelay=12000)
    public void reconcile(){
        long now=System.currentTimeMillis();
        for(String order:store.jdbc().queryForList("select id from purchases where status='PENDING' and created<?",String.class,now-12000))store.fail(order,5105);
        for(String order:store.jdbc().queryForList("select id from purchases where status='CREATED' and expires<=?",String.class,now)){
            try{store.transition(order,0,"CREATED","CANCELLED");}catch(Problem p){log.info("Concurrent transition {}",order);}
        }
        for(String order:store.jdbc().queryForList("select id from purchases where recovery=true",String.class))release(order);
    }
}
