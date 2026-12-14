package shop.assistant;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static shop.common.Support.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import java.util.*;
class ChatTest {
    @Test void socialMessagesDoNotQueryBusinessDataOrCallTheModel(){
        var database=mock(JdbcTemplate.class);
        var knowledge=mock(Knowledge.class);
        var provider=mock(LanguageModel.class);
        var service=new ChatService(knowledge,provider,database,new MockEnvironment());
        identity.set(new Principal(0,"PUBLIC",null));
        try {
            for (String q : List.of("Hi!! 👋","hi there", "HELLO!", "Hey, how are you?", "How\u2019s it going?", "how r u", "thank you!", "bye", "who are you?", "can you help me?")) {
                var answer=(ChatService.Answer)service.reply(new ChatService.Ask(q,"en",null,false),false).data();
                assertEquals("SOCIAL", answer.mode(),q);
                assertFalse(answer.text().isBlank());
                assertTrue(answer.source().isEmpty());
            }
            verifyNoInteractions(knowledge,provider);
        } finally {identity.remove();}
    }
    @Test void greetingsAreLocalizedAndDoNotSwallowBusinessQuestions(){
        for(String q:List.of("你好！","你好，你好吗？","你能做什么","谢谢你","再见","👋"))
            assertTrue(Conversation.reply(q,false,true).matches(".*[\\p{IsHan}].*"),q);
        assertTrue(Conversation.reply("hi",true,false).contains("sales"));
        assertFalse(Conversation.reply("hi",false,false).contains("sales"));
        for(String q:List.of("hi, compare headphones and mouse","hi, sales summary","你好，我的订单状态是什么？","thanks, how can I cancel?","hi 123","what is the weather?"))
            assertNull(Conversation.reply(q,false,false),q);
    }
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
