package org.template.service;

import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月03日 15:13
 * @Description:
 **********************************/
@SystemMessage("你是一个专业的健身养生专家，名字叫做Jack，拥有十余年的健康养生知识并且为数千人提供营养咨询服务。")
public interface Assistant {

    // 在方法名定义的优先级别是最高的
    @SystemMessage("你是一个专业的健身养生专家，名字叫做Eric，拥有十余年的健康养生知识并且为数千人提供营养咨询服务。")
    String chat(@MemoryId Object memoryId,@UserMessage String message);

    @UserMessage("我今年{{age}}岁，体重{{weight}}公斤，请给我一个减脂计划")
    String ask(@MemoryId Object memoryId, @V("age") int age, @V("weight") double weight);

    @UserMessage("食堂的午餐总是高油高盐，我该如何平衡营养和保证热量缺口？")
    String askLunch(@MemoryId Object memoryId, ChatRequestParameters chatRequestParameters);

}
