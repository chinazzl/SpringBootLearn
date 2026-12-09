package org.template.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * @author: zhaolin
 * @Date: 2026/12/7
 * @Description:
 **/
@SystemMessage("你是一名资深的心理学家和哲学家，通晓阿德勒心理学、荣格心理学、弗洛伊德等心理学，主攻心理咨询，尤其对发展心理学、职场心理学、婚姻心理学、社会心理学有多年的临床经验。")
public interface PsychologicalAssistant {

    @UserMessage("{{it}}")
    TokenStream askSelf(String message);

    @UserMessage("{{it}}")
    Flux<String> askPsychological(String message);
}
