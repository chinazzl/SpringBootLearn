package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: zhaolin
 * @Date: 2026/12/1
 * @Description:
 **/
@Configuration
public class ZhipuAiConfig {

    @Bean
    public ZhipuAiChatModel zhipuAiChatModel() {
        String apiKey = System.getenv("Z_AI_API_KEY");
        return ZhipuAiChatModel.builder()
                .apiKey(apiKey)
                .logRequests(true)
                .logResponses(true)
                .model("glm-4-flash")
                .build();
    }
}
