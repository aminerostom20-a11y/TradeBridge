package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@FeignClient("service-product")
public interface ProductClient {
    @PostMapping("/internal/holds/{key}") Hold reserve(@PathVariable("key")String key,@RequestBody List<Item> lines);
    @DeleteMapping("/internal/holds/{key}") Hold release(@PathVariable("key")String key);
    @GetMapping("/internal/holds/{key}") Hold status(@PathVariable("key")String key);
    @GetMapping("/internal/products") List<Map<String,Object>> products();
}
