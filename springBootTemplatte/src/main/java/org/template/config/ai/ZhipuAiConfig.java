package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.community.model.zhipu.ZhipuAiStreamingChatModel;
import dev.langchain4j.model.chat.request.ResponseFormat;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: zhaolin
 * @Date: 2026/12/1
 * @Description: 免费的模型： glm-4.7-flash、GLM-4.6V-Flash（支持视觉推理）、GLM-4.5-Flash、GLM-4.1V-Thinking-Flash（支持视觉推理）
 **/
@Configuration
public class ZhipuAiConfig {

    @Bean
    public ZhipuAiChatModel zhipuAiChatModel() {
        String apiKey = System.getenv("Z_AI_API_KEY");
        return ZhipuAiChatModel.builder()
                .apiKey(apiKey)
                .responseFormat(ResponseFormat.JSON)
                .logRequests(true)
                .logResponses(true)
                .model("glm-4-flash")
                .build();
    }

    @Bean
    public ZhipuAiStreamingChatModel zhipuAiStreamingChatModel() {
        String apiKey = System.getenv("Z_AI_API_KEY");
        return ZhipuAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .logRequests(true)
                .logResponses(true)
                .model("glm-4-flash")
                .build();
    }
}
