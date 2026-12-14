package shop.common;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.util.*;
import java.security.Key;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.type.TypeReference;

public final class Support {
    public static final ObjectMapper JSON=new ObjectMapper().findAndRegisterModules()
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    public static final ThreadLocal<Principal> identity=new ThreadLocal<>();
    public static final ThreadLocal<String> trace=new ThreadLocal<>();
    public record Principal(long id,String role,String auth) {}
    public static final String INTERNAL=System.getenv("TB_INTERNAL");
    private static Key key(){return Keys.hmacShaKeyFor(Base64.getDecoder().decode(System.getenv("TB_SIGNING")));}
    public static String issue(long id,String role){
        return Jwts.builder().setIssuer("tradebridge").setSubject(""+id).claim("role",role)
          .setExpiration(new Date(System.currentTimeMillis()+28800000)).signWith(key()).compact();
    }
    public static Principal authenticate(String path,String auth){
        boolean open=path.matches("/api/(auth/(login|register)|products(/\\d+)?|chat/customer|store)");
        if(open && (auth==null || path.startsWith("/api/auth/")))return new Principal(0,"PUBLIC",null);
        Principal p;
        try{
            if(auth==null || !auth.startsWith("Bearer "))throw new IllegalArgumentException();
            Claims claims=Jwts.parserBuilder().requireIssuer("tradebridge").setSigningKey(key()).build()
               .parseClaimsJws(auth.substring(7)).getBody();
            if(claims.getExpiration()==null)throw new IllegalArgumentException();
            p=new Principal(Long.parseLong(claims.getSubject()),claims.get("role",String.class),auth);
        }catch(Exception e){throw new Problem(401,401);}
        boolean admin=path.matches("/api/(admin/.*|demo/.*|chat/admin)");
        require(open?Set.of("CUSTOMER","ADMIN").contains(p.role()):(admin?"ADMIN":"CUSTOMER").equals(p.role()),403,403);
        return p;
    }
    public static long uid(){return identity.get().id();}
    public static String id(){return UUID.randomUUID().toString();}
    public static class Problem extends RuntimeException{
        public final int http,code;
        public Problem(int http,int code){super("Business error "+code);this.http=http;this.code=code;}
    }
    public static void require(boolean condition,int status,int code){if(!condition)throw new Problem(status,code);}
    public static String field(String s,int max){require(s!=null&&!s.isBlank()&&s.length()<=max,400,400);return s.trim();}
    public static String json(Object value){
        try{return JSON.writeValueAsString(value);}catch(Exception e){throw new IllegalStateException(e);}
    }
    public static <T> T read(String s,Class<T> type){
        try{return JSON.readValue(s,type);}catch(Exception e){throw new IllegalStateException(e);}
    }
    public record Result(int code,String message,Object data,String traceId){}
    public static Result ok(Object o){return new Result(0,"OK",o,trace.get());}
    public record Item(long productId,int quantity){}
    public record Person(long id,String name,String address){}
    public record Line(long productId,String en,String zh,String image,int quantity,java.math.BigDecimal unitPrice,java.math.BigDecimal lineTotal){}
    public record Hold(String state,List<Line> items){}
    public record Instance(String instanceId,int port){}
}
