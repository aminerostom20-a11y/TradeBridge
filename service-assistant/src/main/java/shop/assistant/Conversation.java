package shop.assistant;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Match whole social messages only. Mixed requests still need the usual store checks. */
final class Conversation {
    private Conversation() {}

    private static final Pattern GREETING = Pattern.compile(
        "^(?:(?:hi+|hello+|hey+|hiya|howdy|yo|greetings|good (?:morning|afternoon|evening)|morning)" +
        "(?: (?:there|friend|tradebridge|buddy|bot|assistant))?(?: |$)|(?:你好呀?|您好|嗨+|哈[啰喽]|早上好|下午好|晚上好|早安|在吗) *)");

    static String reply(String input, boolean admin, boolean zh) {
        String q = Normalizer.normalize(input, Normalizer.Form.NFKC)
            .replaceAll("['’]", "")
            .replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
        if (q.isEmpty()) {
            if (!input.contains("👋")) return null;
            q = "hi";
        }
        String body = GREETING.matcher(q).replaceFirst("");
        if (body.isEmpty()) {
            if (admin) return zh ? "你好！今天想看看销售情况，还是查一下哪些商品需要补货？"
                                 : "Hi! Would you like a sales update or a look at what’s low in stock?";
            return zh ? "你好！欢迎来到 TradeBridge。今天想找什么商品？"
                      : "Hi! Welcome to TradeBridge. What are you looking for today?";
        }
        if (body.matches("(?:how (?:are|r) (?:you|u)(?: doing)?|how(?:s| is) it going|how(?:s| is) your day|whats up|sup|how do you do)(?: today)?|(?:你|您)?(?:最近)?怎么样|(?:你|您)?好吗|最近好吗|今天过得怎么样"))
            return zh ? "我很好，谢谢关心！你呢？今天有什么我可以帮忙的吗？"
                      : "I’m doing well, thanks for asking! How are you? What can I help you with today?";
        if (body.matches("thank(?:s| you)(?: so much| very much| a lot)?|thx|ty|cheers|谢谢(?:你|您|啦)?|多谢|感谢"))
            return zh ? "不客气！还有什么想问的，随时告诉我。" : "You’re welcome! I’m here if you need anything else.";
        if (body.matches("bye+|bye bye|goodbye|good night|see (?:you|ya)(?: later)?|take care|再见|拜拜|晚安|回头见"))
            return zh ? "再见，祝你今天愉快！" : "See you next time! Have a lovely day.";
        if (body.matches("im (?:good|great|fine|well|okay|ok)(?: thanks)?|good thanks|我很好|还不错|挺好的"))
            return zh ? "那就好！有什么我能帮你的吗？" : "Glad to hear it! What can I help you with?";
        if (body.matches("(?:(?:can|could|would|will) (?:you|u) )?help(?: me)?(?: please)?|i need (?:some )?help|what can you (?:do|help (?:me )?with)|who are you|what(?:s| is) your name|what are you|are you (?:there|a bot|an ai)|你是谁|你叫什么(?:名字)?|你能做什么|你能帮我什么|(?:可以|能)帮(?:帮)?我吗|帮助"))
            return admin
                ? (zh ? "我是 TradeBridge 店铺助手。我可以汇总销售情况、查低库存商品，或起草中英文商品介绍。想先看哪一项？"
                      : "I’m the TradeBridge store assistant. I can summarize sales, flag low stock or draft product descriptions in English and Chinese. Where should we start?")
                : (zh ? "我是 TradeBridge 购物助手。我可以帮你比较商品、了解配送方式，登录后还可以查自己的订单。想先了解什么？"
                      : "I’m the TradeBridge shopping assistant. I can compare products, explain delivery or check your orders once you sign in. What would you like to try?");
        return null;
    }

    static String clarify(boolean admin, boolean zh) {
        if (admin) return zh ? "我没找到相关的店铺信息。可以告诉我商品名称，或试试问“哪些商品属于低库存？”"
                             : "I couldn’t find that in the store records. Could you name the product or try “Which items are low in stock?”";
        return zh ? "我还没找到确切的答案。可以换个说法，或告诉我你想了解哪件商品吗？"
                  : "I couldn’t find a reliable answer to that. Could you rephrase it or tell me which product you mean?";
    }
}
