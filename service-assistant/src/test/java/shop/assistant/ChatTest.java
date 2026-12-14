package shop.assistant;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static shop.common.Support.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import java.util.*;
class ChatTest {
    @Test void rolesAndTimeout(){
        JdbcTemplate db=mock(JdbcTemplate.class);
        CatalogReads products=mock(CatalogReads.class);
        OrderReads orders=mock(OrderReads.class);
        when(orders.sales()).thenReturn(Map.of("sales",31,"orders",2,"awaiting",1));
        Knowledge k=new Knowledge(db,products,orders);
        LanguageModel model=(q,e)->"Deterministic response";
        ChatService service=new ChatService(k,model,db,new MockEnvironment());
        identity.set(new Principal(1,"CUSTOMER",null));
        try{
            var question=new ChatService.Ask("Sales summary","en",null,false);
            assertThrows(Problem.class,()->service.reply(question,false));
            verifyNoInteractions(orders);
            identity.set(new Principal(2,"ADMIN",null));
            var answer=(ChatService.Answer)service.reply(question,true).data();
            assertEquals("Deterministic response",answer.text());
            assertTrue(answer.facts().contains("CNY 31"));
            var down=new ChatService(k,(q,e)->{throw new java.net.http.HttpTimeoutException("timeout");},db,new MockEnvironment());
            assertEquals("FAQ",((ChatService.Answer)down.reply(question,true).data()).mode());
        }finally{identity.remove();}
    }
}
