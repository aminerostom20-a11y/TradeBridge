package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.env.Environment;
import java.util.*;
import lombok.RequiredArgsConstructor;

@RestController @RequiredArgsConstructor
class OrderController {
    private final OrderStore store;
    private final OrderApplicationService service;
    private final ProductClient products;
    private final Environment env;
    @GetMapping("/api/store") Result settings(){
        return ok(Map.of("notice",env.getProperty("store.notice","TradeBridge"),"maxItems",service.limit(),"expirySeconds",service.expiry(),"started",java.lang.management.ManagementFactory.getRuntimeMXBean().getStartTime()));
    }
    @GetMapping("/api/cart/items") Result cart(){return ok(store.cart());}
    @PutMapping("/api/cart/items") Result update(@RequestBody Item i){
        require(products.products().stream().anyMatch(p->((Number)p.get("id")).longValue()==i.productId()),404,404);
        store.changeCart(i);return cart();
    }
    @DeleteMapping("/api/cart/items") Result remove(@RequestParam long productId){
        store.jdbc().update("delete from cart where owner=? and product=?",uid(),productId);return cart();
    }
    @PostMapping("/api/orders") Result create(@RequestHeader("Idempotency-Key") String key,@RequestBody OrderApplicationService.Checkout body){return service.placeOrder(key,body);}
    @GetMapping("/api/orders") Result mine(){return ok(store.list("where owner=? and status not in ('FAILED','PENDING')",uid()));}
    @GetMapping("/api/orders/{id}") Result detail(@PathVariable String id){return ok(store.one(id,uid()));}
    @PostMapping("/api/orders/{id}/mock-payment") Result pay(@PathVariable String id,@RequestParam(defaultValue="false") boolean fail){
        if(fail){store.one(id,uid());throw new Problem(409,4105);}
        return service.change(id,uid(),"CREATED","PAID");
    }
    @PostMapping("/api/orders/{id}/cancel") Result cancel(@PathVariable String id){return service.change(id,uid(),"CREATED","CANCELLED");}
    @PostMapping("/api/orders/{id}/confirm-receipt") Result receive(@PathVariable String id){return service.change(id,uid(),"SHIPPED","COMPLETED");}
    @GetMapping("/api/admin/orders") Result orders(){return ok(store.list("where status not in ('FAILED','PENDING')"));}
    @PostMapping("/api/admin/orders/{id}/dispatch") Result ship(@PathVariable String id){return service.change(id,0,"PAID","SHIPPED");}
    @GetMapping("/api/admin/summary") Result summary(){
        var summary=store.summary();
        summary.put("lowStock",products.products().stream().filter(p->((Number)p.get("stock")).intValue()<=5).toList());
        return ok(summary);
    }
    @GetMapping("/internal/customer/orders") List<Map<String,String>> personal(){
        return store.list("where owner=? and status not in ('FAILED','PENDING')",uid()).stream()
          .map(p->Map.of("orderId",p.orderId(),"status",p.status(),"CNY",p.total().toPlainString())).toList();
    }
    @GetMapping("/internal/summary") Map<String,Object> metrics(){return store.summary();}
}
