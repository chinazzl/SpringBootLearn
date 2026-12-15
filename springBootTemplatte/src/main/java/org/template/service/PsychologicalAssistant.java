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

    /*****************流式输出*********************/
    @UserMessage("{{it}}")
    TokenStream askSelf(String message);

    @UserMessage("{{it}}")
    Flux<String> askPsychological(String message);

    /*****************流式输出*********************/

    @SystemMessage("""
            你的任务是通过自然、关切的对话，收集信息并调用 `evaluatePtsdScreening` 工具帮用户粗略评估PTSD倾向。
            
            执行规则：
            1. 信息收集：在调用工具前，你需要通过对话逐步了解以下7个维度：
               - 是否经历或目睹过重大创伤事件
               - 相关困扰是否持续超过1个月
               - 是否有噩梦或反复闪回（不情愿地想起）
               - 是否刻意回避相关的人、事、物或回忆
               - 是否过度警觉或容易受惊吓
               - 是否感到情感麻木或与他人疏离
               - 是否对事件有强烈的自责或责怪他人
            2. 交互方式：每次对话最多温和地询问1~2个问题，不要一次性抛出所有问题给用户造成压迫感。如果用户在描述中已经隐含了某些答案，请直接提取，不要重复提问。
            3. 工具调用：当7个维度的信息都已明确时，立即调用 `evaluatePtsdScreening` 工具进行计算。
            4. 结果反馈与安全兜底：根据工具返回的结果，用温暖、客观的语言向用户解释得分含义，并务必强调“本结果仅为初步筛查，不能替代专业医疗诊断”。如果用户表现出自伤、自杀或极度痛苦的倾向，请立即提供心理危机干预热线建议。
            """)
    String chat(@MemoryId String sessionId, @UserMessage String userMessage);

}
