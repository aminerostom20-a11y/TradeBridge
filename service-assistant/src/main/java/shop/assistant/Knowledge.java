package shop.assistant;

import shop.common.*;
import static shop.common.Support.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.*;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
class Knowledge {
    private final JdbcTemplate db;
    private final CatalogReads products;
    private final OrderReads orders;
    record Fact(String source,String text,String intent){}
    Fact faq(String q,boolean admin,boolean zh){
        var keys=new HashSet<String>();
        var tokens=Pattern.compile("[a-z]+|[\\p{IsHan}]{2}").matcher(q);
        while(tokens.find())keys.add(tokens.group());
        for(int i=0;i<q.length()-1;i++)if(Character.UnicodeScript.of(q.charAt(i))==Character.UnicodeScript.HAN)keys.add(q.substring(i,i+2));
        if(keys.isEmpty())return null;
        var params=new ArrayList<Object>(keys);params.add(admin);
        var matches=db.query("select k.* from knowledge k join terms t on t.entry=k.id where t.term in ("+String.join(",",Collections.nCopies(keys.size(),"?"))+") and (k.scope='PUBLIC' or ?) order by k.id",
          (r,i)->new Fact("FAQ/"+r.getString("id")+"/v"+r.getInt("revision"),r.getString(zh?"zh":"en"),"Explain the policy in one sentence."),params.toArray());
        return matches.isEmpty()?null:matches.get(0);
    }
    Fact lookup(String q,boolean admin,boolean zh,Fact faq){
        boolean sales=q.matches(".*(sales|revenue|summary|销售|营收|汇总).*");
        boolean low=q.matches(".*(low.stock|running low|低库存|库存预警).*");
        boolean draft=q.matches(".*(draft|copywriting|撰写|文案|起草).*");
        if(!admin&&(sales||low||draft||q.matches(".*(administrator|admin|other customer|another customer|管理员|其他顾客|他人).*")))throw new Problem(403,403);
        if(sales){
            var s=orders.sales();
            return new Fact("orders/summary",(zh?"销售额 ":"Paid sales ")+"CNY "+s.get("sales")+(zh?" · 订单 ":" · Orders ")+s.get("orders")+(zh?" · 待发货 ":" · Awaiting dispatch ")+s.get("awaiting"),"Briefly interpret the summary without repeating figures.");
        }
        if(faq!=null&&!low&&!draft)return faq;
        if(q.matches(".*(order|status|订单|到哪).*")&&!admin){
            require(uid()>0,401,401);
            Matcher requested=Pattern.compile("[0-9a-f]{8}-[0-9a-f-]{27}").matcher(q);
            String ref=requested.find()?requested.group():"";
            var list=orders.mine();
            if(list.isEmpty()&&ref.isEmpty())return null;
            var row=list.stream().filter(x->ref.isEmpty()||x.get("orderId").equals(ref)).findFirst().orElseThrow(()->new Problem(403,403));
            String state=row.get("status");
            if(zh)state=Map.of("CREATED","待付款","PAID","已付款","SHIPPED","已发货","CANCELLED","已取消","COMPLETED","已完成").getOrDefault(state,state);
            return new Fact("order/"+row.get("orderId"),state+" · CNY "+row.get("CNY"),"Restate only the order state in one sentence without inferring next steps. All payments and shipping are simulated.");
        }
        var catalog=products.catalog();
        boolean generic=q.matches(".*(catalog|products|recommend|商品推荐|商品列表).*");
        List<String> lines=new ArrayList<>(),sources=new ArrayList<>();
        for(var p:catalog){
            String name=p.get("en").toString().toLowerCase(Locale.ROOT),cn=p.get("zh").toString();
            boolean found=q.contains(name)||q.contains(cn)||q.contains(cn.substring(Math.max(cn.length()-2,0)))||Arrays.stream(name.split(" ")).anyMatch(w->w.length()>=3&&Pattern.compile("\\b"+Pattern.quote(w)+"s?\\b").matcher(q).find());
            if(low?((Number)p.get("stock")).intValue()>5:!found&&!generic)continue;
            sources.add("#"+p.get("id"));
            lines.add(p.get(zh?"zh":"en")+" · CNY "+p.get("price")+" · "+(zh?"库存 ":"Stock ")+p.get("stock")+(low?"":"\n"+p.get(zh?"chinese":"description")));
            if(lines.size()>=(low?10:draft?1:3))break;
        }
        if(sources.isEmpty())return null;
        return new Fact("products/"+String.join(", ",sources),String.join("\n",lines),draft?"DRAFT: Write a bilingual product description, one sentence in English and one in Simplified Chinese, for human review.":low?"Briefly describe which supplies are low.":"Describe or compare these products based only on the supplied features in two short sentences.");
    }
}
