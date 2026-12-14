package shop.order;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient("service-user")
public interface UserClient {
    @GetMapping("/internal/customer/{address}") Person verify(@PathVariable("address")long address);
    @GetMapping("/internal/instance") Instance instance();
}
