package shop.user;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.*;

@RestController
public class UserController {
    private final Accounts accounts;
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder hash=new BCryptPasswordEncoder();
    @Value("${server.port}") int port;
    UserController(Accounts accounts,JdbcTemplate db){this.accounts=accounts;this.db=db;}
    record Login(String email,String password,String name){}
    record Address(Long id,String detail){}
    private String email(Login x){
        String mail=field(x.email(),125).toLowerCase(Locale.ROOT);
        require(mail.matches("[^ @]+@[^ @]+\\.[^ @]+")&&x.password()!=null&&x.password().length()>=8&&x.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72,400,400);
        return mail;
    }
    private Object profile(Account a){
        require(a!=null&&a.getActive(),401,401);
        return Map.of("id",a.getId(),"role",a.getRole(),"email",a.getEmail(),"name",a.getName());
    }
    @PostMapping("/api/auth/register") Result register(@RequestBody Login x){
        var a=new Account();a.setName(field(x.name(),64));a.setEmail(email(x));a.setPass(hash.encode(x.password()));a.setRole("CUSTOMER");
        try{accounts.insert(a);}catch(org.springframework.dao.DuplicateKeyException e){throw new Problem(409,409);}
        return ok(profile(accounts.selectById(a.getId())));
    }
    @PostMapping("/api/auth/login") Result login(@RequestBody Login x){
        Account a=accounts.selectOne(new QueryWrapper<Account>().eq("email",email(x)));
        require(a!=null&&a.getActive()&&hash.matches(x.password(),a.getPass()),401,401);
        return ok(Map.of("token",issue(a.getId(),a.getRole()),"user",profile(a)));
    }
    @GetMapping("/api/me") Result me(){return ok(profile(accounts.selectById(uid())));}
    @PutMapping("/api/me") Result edit(@RequestBody Login x){
        db.update("update account set name=? where id=?",field(x.name(),64),uid());return me();
    }
    @GetMapping("/api/me/addresses") Result addresses(){return ok(db.queryForList("select id,detail from address where owner=? order by id",uid()));}
    @PostMapping("/api/me/addresses") Result add(@RequestBody Address x){
        db.update("insert into address(owner,detail) values(?,?)",uid(),field(x.detail(),255));return addresses();
    }
    @PutMapping("/api/me/addresses") Result change(@RequestBody Address x){
        require(db.update("update address set detail=? where owner=? and id=?",field(x.detail(),255),uid(),x.id())==1,404,404);return addresses();
    }
    @GetMapping("/api/admin/customers") Result customers(){
        require("ADMIN".equals(identity.get().role()),403,403);
        return ok(db.queryForList("""
            select id, name, active, created,
                case when email like 'bench-%@example.test' then true else false end as benchmark
            from account where role='CUSTOMER' order by created desc, id desc
            """));
    }
    @GetMapping("/internal/customer/{address}") Person check(@PathVariable long address){
        var a=accounts.selectById(uid());profile(a);
        var list=db.queryForList("select detail from address where owner=? and id=?",String.class,uid(),address);
        require(!list.isEmpty(),403,403);return new Person(uid(),a.getName(),list.get(0));
    }
    @GetMapping("/internal/instance") Instance instance(){return new Instance("service-user@127.0.0.1:"+port,port);}
}
