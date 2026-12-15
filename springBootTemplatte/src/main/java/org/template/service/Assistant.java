package org.template.service;

import dev.langchain4j.data.message.Content;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.service.*;
import org.template.enums.Enough;

import java.util.List;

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

    /********结构化输出*******/
    @UserMessage("我的晚饭没有吃，只吃了些{{it}}，卡路里能有多少？正常成人一天的消耗卡路里是多少？")
    Result<List<String>> askCalorie(String food);

    @UserMessage("每天晚上不吃碳水，支持一些水果能瘦吗？")
    boolean isBeThin();

    @UserMessage("早上吃了一个茄子包子，一杯豆浆，中午吃了一个豆沙饼，一碗碗杂面，晚上吃了一些葡萄，这一天的热量和营养够吗？")
    Enough hotEnough();

    @UserMessage("{{it}}")
    String askBmiUseTools(String msg);


    String askSport(Content content);

}
