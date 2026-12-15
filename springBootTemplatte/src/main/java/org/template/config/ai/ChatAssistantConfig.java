package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.template.service.AnimalAssistant;
import org.template.service.Assistant;
import org.template.service.PsychologicalAssistant;

import java.util.List;

/**
 * @author: zhaolin
 * @Date: 2026/12/12
 * @Description:
 **/
@Configuration
public class ChatAssistantConfig {

    @Bean
    public Assistant assistant(ZhipuAiChatModel zhipuAiChatModel, PersistentChatMemoryStore persistentChatMemoryStore) {
        return AiServices.builder(Assistant.class)
                .chatModel(zhipuAiChatModel)
                // 优先级别最低
                .systemMessageProvider(modelId -> "你是一个专业的健身养生专家，名字叫做Alice，拥有十余年的健康养生知识并且为数千人提供营养咨询服务。")
                .chatMemoryProvider(modelId -> MessageWindowChatMemory
                        .builder()
                        .id(modelId)
                        .maxMessages(10)
                        .alwaysKeepSystemMessageFirst(true)
                        .chatMemoryStore(persistentChatMemoryStore)
                        .build()
                )
                .tools(List.of(new PersonalHealthTools()))
                .systemMessageTransformer(msg -> StringUtils.isBlank(msg) ? "": msg + "\n结尾增加祝福的语言")
                .chatRequestTransformer(request -> {
                    return request.toBuilder()
                            .modelName("glm-4.5-flash")
                            .build();
                })
                .build();
    }

    @Bean
    public PsychologicalAssistant psychologicalAssistant(ZhipuAiStreamingChatModel zhipuAiStreamingChatModel, PersistentChatMemoryStore persistentChatMemoryStore) {
        return AiServices.builder(PsychologicalAssistant.class)
                .streamingChatModel(zhipuAiStreamingChatModel)
                .chatMemoryProvider(modelId -> MessageWindowChatMemory
                        .builder()
                        .id(modelId)
                        .maxMessages(10)
                        .alwaysKeepSystemMessageFirst(true)
                        .chatMemoryStore(persistentChatMemoryStore)
                        .build()
                )
                // 注册工具
                .tools(List.of(new PtsdScreeningTools()))
                .build();
    }

    @Bean
    public AnimalAssistant animalAssistant(ZhipuAiChatModel zhipuAiChatModel, PersistentChatMemoryStore persistentChatMemoryStore) {
        return AiServices.builder(AnimalAssistant.class)
                .chatModel(zhipuAiChatModel)
                .chatMemoryProvider(modelId -> MessageWindowChatMemory
                        .builder()
                        .id(modelId)
                        .maxMessages(10)
                        .alwaysKeepSystemMessageFirst(true)
                        .chatMemoryStore(persistentChatMemoryStore)
                        .build()
                )
                .tools(List.of(new AnimalRegistry()))
                .systemMessageTransformer(msg -> StringUtils.isBlank(msg) ? "": msg + "\n结尾增加祝福的语言")
                .chatRequestTransformer(request -> {
                    return request.toBuilder()
                            .modelName("glm-4.5-flash")
                            .build();
                })
                .build();
    }
}
