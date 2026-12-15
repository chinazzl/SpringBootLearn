package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.template.service.MedicalMapAssistant;

import java.util.List;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 11:30
 * @Description:
 **********************************/
@Configuration
public class AssistantConfig {

    @Resource
    HealthTool healthTool;

    @Bean
    public MedicalMapAssistant medicalMapAssistant(ZhipuAiChatModel zhipuAiChatModel,PersistentChatMemoryStore persistentChatMemoryStore) {
        return AiServices.builder(MedicalMapAssistant.class)
                .chatModel(zhipuAiChatModel)
                .chatMemoryProvider(memoryId -> {
                    return new MessageWindowChatMemory.Builder()
                            .alwaysKeepSystemMessageFirst(true)
                            .chatMemoryStore(persistentChatMemoryStore)
                            .id(memoryId)
                            .maxMessages(200)
                            .build();
                })
                .tools(healthTool)
                .build();

    }

}
