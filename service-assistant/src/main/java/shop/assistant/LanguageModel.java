package shop.assistant;

import shop.common.*;
import static shop.common.Support.*;
public interface LanguageModel {
    String explain(String instruction,String evidence) throws Exception;
}
