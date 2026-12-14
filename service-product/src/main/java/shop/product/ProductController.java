package shop.product;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import java.util.*;
import lombok.RequiredArgsConstructor;
import shop.product.Catalogue.Product;

@RestController @RequiredArgsConstructor
class ProductController {
    private final Catalogue catalog;
    @GetMapping("/api/products") Result products(@RequestParam(defaultValue="en")String locale,
        @RequestParam(defaultValue="false") boolean all){
        if(all)require(identity.get().role().equals("ADMIN"),403,403);
        return ok(catalog.query(all?"order by id":"where active order by id"));
    }
    @GetMapping("/api/products/{id}") Result product(@PathVariable long id,@RequestParam(defaultValue="en") String locale){
        catalog.count();return ok(catalog.detail(id,locale.equals("zh-CN")?"zh-CN":"en"));
    }
    @PostMapping("/api/admin/products") Result create(@RequestBody Product p){catalog.save(p,true);return products("en",true);}
    @PutMapping("/api/admin/products") Result update(@RequestBody Product p){catalog.save(p,false);return products("en",true);}
    @DeleteMapping("/api/admin/products") Result remove(@RequestParam long id){catalog.remove(id);return ok(id);}
    record Amount(Integer stock){}
    @PutMapping("/api/admin/stock/{id}") Result stock(@PathVariable long id,@RequestBody Amount a){
        require(a.stock()!=null,400,400);catalog.stock(id,a.stock());return ok(id);
    }
    @GetMapping("/internal/products") List<Product> list(){return catalog.query("where active order by id");}
    @GetMapping("/internal/holds/{key}") Hold find(@PathVariable String key){return catalog.status(key);}
    @PostMapping("/internal/holds/{key}") Hold hold(@PathVariable String key,@RequestBody List<Item> items){return catalog.reserve(key,items);}
    @DeleteMapping("/internal/holds/{key}") Hold cancel(@PathVariable String key){return catalog.release(key);}
}

@RestController @Profile("demo") @RequiredArgsConstructor
class CacheDiagnostics {
    private final Catalogue catalog;
    private final org.springframework.cache.CacheManager cache;
    @GetMapping("/api/demo/cache") Result stats(){
        long reads=catalog.hitsAndMisses(),queries=catalog.misses();
        return ok(Map.of("reads",reads,"misses",queries,"hits",reads-queries,"provider",cache.getClass().getSimpleName()));
    }
}
