package shop.common;

import feign.*;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import static shop.common.Support.*;

@Configuration
@RestControllerAdvice
public class WebConfig {
    @Bean RequestInterceptor propagate(){
        return t->{
            if(t.url().startsWith("/internal/"))t.header("X-Service-Key",INTERNAL);
            if(identity.get()!=null&&identity.get().auth()!=null)t.header("Authorization",identity.get().auth());
            t.header("X-Request-Id",trace.get()==null?id():trace.get());
        };
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<Result> error(Exception ex){
        int status=500,code=500;
        if(ex instanceof Problem p){status=p.http;code=p.code;}
        else if(ex instanceof FeignException f){
            status=f.status()>0?f.status():503;
            code=status;
            try{code=JSON.readTree(f.contentUTF8()).path("code").asInt(status);}catch(Exception ignored){code=status;}
        }else if(ex instanceof org.springframework.web.bind.ServletRequestBindingException ||
            ex instanceof HttpMessageNotReadableException || ex instanceof IllegalArgumentException ||
            ex instanceof org.springframework.beans.TypeMismatchException){status=code=400;}
        else org.slf4j.LoggerFactory.getLogger(getClass()).error("Trace {} error {}",trace.get(),ex.getClass().getName());
        return ResponseEntity.status(status).body(new Result(code,"Request failed",null,trace.get()));
    }
}
