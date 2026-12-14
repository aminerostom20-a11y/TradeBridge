package shop.common;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import static shop.common.Support.*;

@Component
public class AccessFilter extends OncePerRequestFilter {
    protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
      throws ServletException,IOException {
        String path=req.getRequestURI();
        String tid=req.getHeader("X-Request-Id");
        trace.set(tid!=null&&tid.matches("[a-zA-Z0-9-]{1,80}")?tid:id());
        res.setHeader("X-Request-Id",trace.get());
        try{
            if(path.startsWith("/internal/")){
                require(INTERNAL!=null&&INTERNAL.equals(req.getHeader("X-Service-Key")),403,403);
                if(path.startsWith("/internal/customer/"))identity.set(authenticate("/api/me",req.getHeader("Authorization")));
            }else if(!req.getMethod().equals("OPTIONS")&&!path.equals("/actuator/health")){
                identity.set(authenticate(path,req.getHeader("Authorization")));
            }
            chain.doFilter(req,res);
        }catch(Problem e){
            res.setContentType("application/json");res.setStatus(e.http);
            res.getWriter().write(json(new Result(e.code,"Access denied",null,trace.get())));
        }finally{identity.remove();trace.remove();}
    }
}
