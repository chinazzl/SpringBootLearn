package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.template.service.GeographyAssistant;

/**
 * @author: zhaolin
 * @Date: 2026/12/20
 * @Description:
 **/
@Configuration
public class GeographyAssistantConfig {

    @Bean
    public GeographyAssistant geographyAssistant(ZhipuAiChatModel zhipuAiChatModel,
                                                 EmbeddingStore<TextSegment> embeddingStore,
                                                 EmbeddingModel embeddingModel) {
        return AiServices.builder(GeographyAssistant.class)
                .chatModel(zhipuAiChatModel)
                .contentRetriever(EmbeddingStoreContentRetriever.builder()
                        .embeddingStore(embeddingStore)
                        .embeddingModel(embeddingModel)
                        .build())
                .build();
    }
}
