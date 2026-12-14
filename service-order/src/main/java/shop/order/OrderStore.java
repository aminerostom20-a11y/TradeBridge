package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;

@Repository @RequiredArgsConstructor
public class OrderStore {
    final JdbcTemplate db;
    public JdbcTemplate jdbc(){return db;}
    public record Purchase(String orderId,String status,Person customer,List<Line> items,BigDecimal total,String currency,long created,long expires,String traceId,List<String> history){}
    public record Existing(String orderId,String digest,String status,int error){}
    public Existing existing(long owner,String key){
        return db.query("select * from purchases where owner=? and idem=?",(r,i)->new Existing(r.getString("id"),r.getString("digest"),r.getString("status"),r.getInt("error_code")),owner,key).stream().findFirst().orElse(null);
    }
    void history(String order,String state){
        db.update("insert into history(order_id,state,occurred) values(?,?,?)",order,state,System.currentTimeMillis());
    }
    @Transactional public void begin(String order,long owner,String key,String digest){
        db.update("insert into purchases(id,owner,idem,digest,status,created,trace) values(?,?,?,?,'PENDING',?,?)",order,owner,key,digest,System.currentTimeMillis(),trace.get());
        history(order,"PENDING");
    }
    @Transactional public void complete(String order,Person person,List<Line> lines,int seconds){
        BigDecimal total=lines.stream().map(Line::lineTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        require(db.update("update purchases set status='CREATED',person=?,items=?,total=?,expires=? where id=? and status='PENDING'",json(person),json(lines),total,System.currentTimeMillis()+seconds*1000L,order)==1,409,4103);
        history(order,"CREATED");
        for(Line line:lines)db.update("delete from cart where owner=? and product=?",person.id(),line.productId());
    }
    @Transactional public void fail(String order,int code){
        if(db.update("update purchases set status='FAILED',recovery=true,error_code=? where id=? and status='PENDING'",code,order)==1)history(order,"FAILED");
    }
    @Transactional public void transition(String order,long owner,String from,String to){
        int changed=db.update("update purchases set status=?,recovery=? where id=? and status=? and (owner=? or ?=0) and (?<>'PAID' or expires>?)",to,to.equals("CANCELLED"),order,from,owner,owner,to,System.currentTimeMillis());
        if(changed==0){
            require(one(order,owner).status().equals(to),409,4103);
            return;
        }
        if(to.equals("PAID"))db.update("insert into payment(order_id,amount,paid) select id,total,? from purchases where id=?",System.currentTimeMillis(),order);
        history(order,to);
    }
    public Purchase one(String order,long owner){
        return list("where id=? and (owner=? or ?=0)",order,owner,owner).stream().findFirst().orElseThrow(()->new Problem(404,404));
    }
    public List<Purchase> list(String condition,Object... args){
        return db.query("select * from purchases "+condition+" order by created desc",(r,i)->{
            String order=r.getString("id");
            return new Purchase(order,r.getString("status"),r.getString("person")==null?null:read(r.getString("person"),Person.class),
                r.getString("items")==null?List.of():List.of(read(r.getString("items"),Line[].class)),r.getBigDecimal("total"),"CNY",r.getLong("created"),r.getLong("expires"),r.getString("trace"),
                db.queryForList("select state from history where order_id=? order by seq",String.class,order));
        },args);
    }
    public List<Item> cart(){return db.query("select product,quantity from cart where owner=? order by product",(r,i)->new Item(r.getLong(1),r.getInt(2)),uid());}
    public void changeCart(Item i){
        require(i.quantity()>0&&i.quantity()<=999,400,400);
        db.update("merge into cart key(owner,product) values(?,?,?)",uid(),i.productId(),i.quantity());
    }
    public Map<String,Object> summary(){
        return db.queryForMap("select count(*) as orders,coalesce(sum(case when status in ('PAID','SHIPPED','COMPLETED') then total else 0 end),0) as sales,count(case when status='PAID' then 1 end) as awaiting from purchases where status not in ('PENDING','FAILED')");
    }
}
