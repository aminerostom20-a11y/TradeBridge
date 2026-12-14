package shop.assistant;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.env.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.flow.*;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import jakarta.annotation.PostConstruct;

@Service @RequiredArgsConstructor
public class ChatService {
    private final Knowledge data;
    private final LanguageModel model;
    private final JdbcTemplate db;
    private final Environment env;
    public record Ask(String message,String locale,String session,boolean offline){}
    public record Answer(String session,String mode,String text,String facts,String source,long observed,String language,boolean draft){}
    @PostConstruct void protect(){
        FlowRule rule=new FlowRule("assistant:reply");rule.setCount(5);rule.setGrade(1);FlowRuleManager.loadRules(List.of(rule));
    }
    @SentinelResource(value="assistant:reply",blockHandler="limited")
    public Result reply(Ask ask,boolean admin){
        String q=field(ask.message(),500).toLowerCase(Locale.ROOT).replaceAll("\\s+"," ");
        boolean zh="zh-CN".equals(ask.locale());
        if(q.matches(".*(in english|用英语|用英文).*"))zh=false;
        else if(q.matches(".*(in chinese|用中文|用汉语).*"))zh=true;
        String role=identity.get().role();
        String session=ask.session();
        if(session==null||session.isEmpty()){
            session=id();db.update("insert into sessions(id,owner,role) values(?,?,?)",session,uid(),role);
        }else require(db.queryForObject("select count(*) from sessions where id=? and owner=? and role=?",Integer.class,session,uid(),role)==1,403,403);
        String social=Conversation.reply(q,admin,zh);
        long now=System.currentTimeMillis();
        if(social!=null){
            db.update("insert into audit(session_id,source_id,mode) values(?,?,?)",session,"","SOCIAL");
            return ok(new Answer(session,"SOCIAL",social,"","",now,zh?"zh-CN":"en",false));
        }
        var faq=data.faq(q,admin,zh);
        var fact=data.lookup(q,admin,zh,faq);
        String source="",text=fact==null?Conversation.clarify(admin,zh):"",facts="",mode="MISSING";
        boolean draft=false;
        if(fact!=null){
            try{
                if(ask.offline()&&env.acceptsProfiles(Profiles.of("demo")))throw new java.net.http.HttpTimeoutException("Demo timeout");
                draft=fact.intent().startsWith("DRAFT");
                text=model.explain(fact.intent()+(draft?"":zh?" Answer in Simplified Chinese.":" Answer in English."),fact.text());
                facts=fact.text();source=fact.source();mode="MODEL";
                if(text.matches("(?is).*(refund|money back|transfer|reimburse|款项|退款|退回|到账|转账|返还|扣费|扣款).*")){
                    text=zh?"支付和配送均为模拟操作。":"Payments and shipping are simulated.";
                    mode="VERIFIED";draft=false;
                }
            }catch(Exception e){
                draft=false;
                mode="LIMIT".equals(e.getMessage())?"LIMIT":"CONFIG".equals(e.getMessage())?"CONFIG":"FAQ";
                if(faq!=null){facts=faq.text();source=faq.source();}
                org.slf4j.LoggerFactory.getLogger(ChatService.class).warn("Assistant fallback {} cause={} trace={}",mode,e.getClass().getSimpleName(),trace.get());
            }
        }
        db.update("insert into audit(session_id,source_id,mode) values(?,?,?)",session,source,mode);
        return ok(new Answer(session,mode,text,facts,source,now,zh?"zh-CN":"en",draft));
    }
    public Result limited(Ask ask,boolean admin,BlockException ex){throw new Problem(429,429);}
}
@RestController @RequiredArgsConstructor
class ChatController {
    private final ChatService service;
    @PostMapping("/api/chat/customer") Result customer(@RequestBody ChatService.Ask q){return service.reply(q,false);}
    @PostMapping("/api/chat/admin") Result admin(@RequestBody ChatService.Ask q){return service.reply(q,true);}
}
