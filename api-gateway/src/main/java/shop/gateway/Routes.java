package shop.gateway;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.*;
import org.springframework.web.server.WebFilter;
import org.springframework.http.*;
import org.springframework.web.cors.*;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.core.annotation.Order;
import java.util.List;

@Configuration
class Routes {
    @Bean RouteLocator services(RouteLocatorBuilder builder){
        return builder.routes()
          .route("users",p->p.path("/api/auth/**","/api/me","/api/me/**","/api/admin/customers").uri("lb://service-user"))
          .route("catalog",p->p.path("/api/products","/api/products/**","/api/admin/products","/api/admin/stock/**","/api/demo/cache").uri("lb://service-product"))
          .route("assistant",p->p.path("/api/chat/**").uri("lb://service-assistant"))
          .route("orders",p->p.path("/api/orders","/api/orders/**","/api/cart/**","/api/admin/orders","/api/admin/orders/**","/api/admin/summary","/api/store","/api/demo/**").uri("lb://service-order")).build();
    }
    @Bean @Order(-200) CorsWebFilter cors(){
        CorsConfiguration c=new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://127.0.0.1:5173","http://localhost:5173"));
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization","Content-Type","Idempotency-Key","X-Request-Id"));
        c.setExposedHeaders(List.of("X-Request-Id"));
        var source=new org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",c);
        return new CorsWebFilter(source);
    }
    @Bean @Order(-100) WebFilter verify(){
        return (exchange,chain)->{
            var r=exchange.getRequest();var res=exchange.getResponse();
            String path=r.getURI().getPath();
            if(path.equals("/actuator/health")||r.getMethod()==HttpMethod.OPTIONS)return chain.filter(exchange);
            String tid=id();res.getHeaders().set("X-Request-Id",tid);
            try{
                require(path.startsWith("/api/"),404,404);
                authenticate(path,r.getHeaders().getFirst("Authorization"));
                var cleaned=r.mutate().headers(h->{h.remove("X-Service-Key");h.set("X-Request-Id",tid);}).build();
                return chain.filter(exchange.mutate().request(cleaned).build());
            }catch(Problem p){
                res.setStatusCode(HttpStatus.valueOf(p.http));res.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return res.writeWith(reactor.core.publisher.Mono.just(res.bufferFactory().wrap(json(new Result(p.code,"Access denied",null,tid)).getBytes())));
            }
        };
    }
}
