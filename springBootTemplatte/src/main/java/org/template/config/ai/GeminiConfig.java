package org.template.config.ai;

import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月02日 17:10
 * @Description:
 **********************************/
@Configuration
public class GeminiConfig {

    @Bean
    public GoogleAiGeminiChatModel geminiChatModel() {
        String geminiApiKey = System.getProperty("GEMINI_API_KEY");
        return GoogleAiGeminiChatModel.builder()
                .apiKey(geminiApiKey)
                .logRequests(true)
                .logResponses(true)
                .modelName("gemini-4-hydrogen")
                .build();
    }
}
