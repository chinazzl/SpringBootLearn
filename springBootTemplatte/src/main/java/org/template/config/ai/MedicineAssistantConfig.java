package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolErrorHandlerResult;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.template.service.MedicalMapAssistant;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 11:30
 * @Description:
 **********************************/
@Configuration
public class MedicineAssistantConfig {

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
                // 让LLM重试 当工具参数有问题时（例如，LLM 生成了无效 JSON 或省略了必需参数）
//                .toolArgumentsErrorHandler(((error, context) -> ToolErrorHandlerResult.text(error.getMessage())))
                .toolArgumentsErrorHandler((error, context) -> {throw new RuntimeException(error.getMessage());})
                .build();

    }

}
