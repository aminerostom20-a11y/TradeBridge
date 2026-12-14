package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.*;
import com.alibaba.csp.sentinel.slots.block.degrade.*;
import com.alibaba.csp.sentinel.slots.block.flow.*;
import jakarta.annotation.PostConstruct;
import java.util.*;
import lombok.RequiredArgsConstructor;

@Service
public class Protection {
    @PostConstruct public void setup(){
        List<FlowRule> flow=new ArrayList<>();
        for(String name:List.of("order:checkout","demo:flow")){
            FlowRule rule=new FlowRule(name);
            rule.setGrade(RuleConstant.FLOW_GRADE_QPS);rule.setCount(name.equals("demo:flow")?2:24);
            flow.add(rule);
        }
        FlowRuleManager.loadRules(flow);
        List<DegradeRule> degradation=new ArrayList<>();
        for(String name:List.of("demo:dependency","order:checkout")){
            var rule=new DegradeRule(name);
            rule.setGrade(RuleConstant.DEGRADE_GRADE_EXCEPTION_RATIO);rule.setCount(0.5);
            rule.setMinRequestAmount(name.startsWith("demo")?3:10);rule.setStatIntervalMs(5000);rule.setTimeWindow(5);
            degradation.add(rule);
        }
        DegradeRuleManager.loadRules(degradation);
    }
    @SentinelResource(value="demo:dependency",fallback="unavailable",blockHandler="open")
    public String dependency(boolean fail){
        if(fail)throw new IllegalStateException("Simulated provider failure");
        return "HEALTHY";
    }
    public String unavailable(boolean fail,Throwable ex){return "FALLBACK";}
    public String open(boolean fail,BlockException ex){return "CIRCUIT_OPEN";}
    @SentinelResource(value="demo:flow",blockHandler="busy")
    public String check(){return "ALLOWED";}
    public String busy(BlockException e){return "BLOCKED";}
}

@RestController @Profile("demo") @RequiredArgsConstructor
class Diagnostics {
    private final UserClient users;
    private final Protection protection;
    private final OrderStore store;
    @GetMapping("/api/demo/lb") Result instance(){return ok(users.instance());}
    @GetMapping("/api/demo/protection") Result probe(@RequestParam(defaultValue="false")boolean fail){
        return ok(Map.of("circuit",protection.dependency(fail),"flow",protection.check(),"window",5));
    }
    @GetMapping("/api/demo/recovery") Result recovery(){
        return ok(store.jdbc().queryForList("select id,status,recovery,trace from purchases where error_code=5105 order by created desc limit 5"));
    }
}
