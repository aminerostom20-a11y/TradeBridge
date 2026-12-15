package shop.product;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;

@Service @EnableCaching @RequiredArgsConstructor
public class Catalogue {
    private final JdbcTemplate db;
    final AtomicLong queries=new AtomicLong(),reads=new AtomicLong();
    public long hitsAndMisses(){return reads.get();}
    public long misses(){return queries.get();}
    public void count(){reads.incrementAndGet();}
    public record Product(long id,String en,String zh,String description,String chinese,String category,String image,BigDecimal price,int stock,boolean active) implements java.io.Serializable {}
    List<Product> query(String condition,Object... args){
        return db.query("select * from product "+condition,(r,i)->new Product(r.getLong("id"),r.getString("en"),r.getString("zh"),r.getString("description"),r.getString("chinese"),r.getString("category"),r.getString("image"),r.getBigDecimal("price"),r.getInt("stock"),r.getBoolean("active")),args);
    }
    @Cacheable(value="catalog",key="#id + ':' + #locale")
    public Product detail(long id,String locale){
        queries.incrementAndGet();
        List<Product> rows=query("where active and id=?",id);
        require(!rows.isEmpty(),404,404);return rows.get(0);
    }
    @CacheEvict(value="catalog",allEntries=true)
    public void save(Product p,boolean create){
        require(p.price()!=null&&p.price().signum()>0&&p.price().scale()<=2&&p.price().compareTo(new BigDecimal("1000000"))<0&&p.stock()>=0&&p.stock()<1000000,400,400);
        field(p.en(),80);field(p.zh(),80);field(p.description(),600);field(p.chinese(),600);
        require(Set.of("paper","writing","tech","tools","everyday").contains(field(p.category(),32))&&field(p.image(),80).matches("[a-z0-9-]+"),400,400);
        if(create)db.update("insert into product(en,zh,description,chinese,category,image,price,stock,active) values(?,?,?,?,?,?,?,?,?)",p.en(),p.zh(),p.description(),p.chinese(),p.category(),p.image(),p.price(),p.stock(),p.active());
        else require(db.update("update product set en=?,zh=?,description=?,chinese=?,category=?,image=?,price=?,active=?,updated=current_timestamp where id=?",p.en(),p.zh(),p.description(),p.chinese(),p.category(),p.image(),p.price(),p.active(),p.id())==1,404,404);
    }
    @CacheEvict(value="catalog",allEntries=true)
    public void stock(long id,int qty){
        require(qty>=0&&qty<1000000,400,400);
        require(db.update("update product set stock=?,updated=current_timestamp where id=?",qty,id)==1,404,404);
    }
    @CacheEvict(value="catalog",allEntries=true)
    public void remove(long id){
        require(db.update("update product set active=false where id=?",id)==1,404,404);
    }
    public Hold status(String orderId){
        return db.query("select * from reservation where order_id=?",(r,i)->new Hold(r.getString("state"),List.of(read(r.getString("items"),Line[].class))),orderId)
            .stream().findFirst().orElse(new Hold("ABSENT",List.of()));
    }
    @Transactional @CacheEvict(value="catalog",allEntries=true)
    public Hold reserve(String orderId,List<Item> items){
        Hold existing=status(orderId);
        if(!existing.state().equals("ABSENT"))return existing;
        require(items!=null&&!items.isEmpty(),400,400);
        db.update("insert into reservation(order_id,state,items) values(?,'HELD','[]')",orderId);
        List<Line> lines=new ArrayList<>();
        for(Item item:items.stream().sorted(Comparator.comparingLong(Item::productId)).toList()){
            require(item.quantity()>0,400,400);
            var rows=query("where id=? and active for update",item.productId());
            require(!rows.isEmpty(),404,404);
            Product p=rows.get(0);
            require(db.update("update product set stock=stock-? where id=? and stock>=?",item.quantity(),p.id(),item.quantity())==1,409,4101);
            lines.add(new Line(p.id(),p.en(),p.zh(),p.image(),item.quantity(),p.price(),p.price().multiply(BigDecimal.valueOf(item.quantity()))));
        }
        db.update("update reservation set items=? where order_id=?",json(lines),orderId);
        return new Hold("HELD",lines);
    }
    @Transactional @CacheEvict(value="catalog",allEntries=true)
    public Hold release(String orderId){
        if(db.update("update reservation set state='RELEASED' where order_id=? and state='HELD'",orderId)==1){
            for(Line line:status(orderId).items())db.update("update product set stock=stock+? where id=?",line.quantity(),line.productId());
        }else if(status(orderId).state().equals("ABSENT")){
            // An abort arriving before a delayed reserve leaves a tombstone.
            db.update("insert into reservation(order_id,state,items) values(?,'RELEASED','[]')",orderId);
        }
        return status(orderId);
    }
}
