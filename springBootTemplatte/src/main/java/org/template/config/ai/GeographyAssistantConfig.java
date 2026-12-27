package org.template.config.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;
import dev.langchain4j.store.embedding.filter.comparison.IsEqualTo;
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
    public ContentRetriever embeddingStoreContentRetriever(EmbeddingStore<TextSegment> embeddingStore,
                                                           EmbeddingModel zhipuEmbeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(zhipuEmbeddingModel)
                // 检索 topK；不设置时 LangChain4j 默认取 3
                .maxResults(5)
                // 地理助手只检索地理文档，排除 thinking.txt 等其他文件
                // dynamicFilter 在每次 retrieve(Query) 时执行，传入的 Query 就是用户的问题文本（query.text()）。
                //return null 表示不加过滤，不会报错，退化成普通向量检索——这比静态 IsEqualTo 安全，不会因为没匹配到关键词就筛空。
                //前面的前提是入库 metadata 里真的有 city 字段（得用 CityDocumentSplitter），否则 IsEqualTo("city", "北京") 会像之前一样返回 0 条。
//                .dynamicFilter(query -> {
//                    String text = query.text();
//                    if (text.contains("北京")) {
//                        return new IsEqualTo("city", "北京");
//                    }
//                    if (text.contains("上海")) {
//                        return new IsEqualTo("city", "上海");
//                    }
//                    return null; // 没识别出城市就全库按向量相似度检索
//                })
                //如果是"按登录用户隔离"这种场景，更适合从上下文拿值，而不是从问题文本里抠：
//                .dynamicFilter(query -> new IsEqualTo("userId", SecurityUtils.currentUserId()))
                .filter(new IsEqualTo(Document.FILE_NAME, "中国地理信息.txt"))
                .build();
    }

    @Bean
    public GeographyAssistant geographyAssistant(ZhipuAiChatModel zhipuAiChatModel,
                                                 ContentRetriever embeddingStoreContentRetriever) {
        return AiServices.builder(GeographyAssistant.class)
                .chatModel(zhipuAiChatModel)
                .contentRetriever(embeddingStoreContentRetriever)
                .build();
    }
}
