package org.template.ai;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.ContentMetadata;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.service.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.service.GeographyAssistant;

/**
 * @author: zhaolin
 * @Date: 2026/12/20
 * @Description:
 **/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class Langchain4jRAGTest {

    private static final String QUESTION = "北京有什么人文？还要写出读取的是哪个文件，文件名是什么？原文是什么？";

    @Resource
    GeographyAssistant geographyAssistant;

    @Resource
    @Qualifier("embeddingStoreContentRetriever")
    ContentRetriever contentRetriever;

    @Test
    public void testEasyRag() {
        // 1. 先单独看检索器返回了哪些片段、相似度多少（topK 由 maxResults 决定）
        log.info("===== 检索阶段 =====");
        for (Content content : contentRetriever.retrieve(new Query(QUESTION))) {
            TextSegment segment = content.textSegment();
            Object score = content.metadata().get(ContentMetadata.SCORE);
            log.info("score={} metadata={} text=\n{}\n", score, segment.metadata().toMap(), segment.text());
        }

        // 2. 再看 AiServices 实际发给模型的来源片段与回答
        log.info("===== 问答阶段 =====");
        Result<String> chat = geographyAssistant.chat(QUESTION);
        log.info("检索来源数：{}", chat.sources().size());
        for (Content source : chat.sources()) {
            log.info("source score={} metadata={}",
                    source.metadata().get(ContentMetadata.SCORE),
                    source.textSegment().metadata().toMap());
        }
        log.info("读取结果：{}", chat.content());
    }
}
