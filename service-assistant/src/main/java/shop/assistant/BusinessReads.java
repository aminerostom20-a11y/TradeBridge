package shop.assistant;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.*;

@FeignClient("service-product")
interface CatalogReads {
    @GetMapping("/internal/products") List<Map<String,Object>> catalog();
}
@FeignClient("service-order")
interface OrderReads {
    @GetMapping("/internal/customer/orders") List<Map<String,String>> mine();
    @GetMapping("/internal/summary") Map<String,Object> sales();
}
