package org.template.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.service.Result;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.service.GeographyAssistant;

import java.util.List;

/**
 * @author: zhaolin
 * @Date: 2026/12/20
 * @Description:
 **/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class Langchain4jRAGTest {

    private static final List<Document> DOCUMENTS = FileSystemDocumentLoader.loadDocumentsRecursively("/Users/zhaolin/IDEA Project/SpringBootLearn/springBootTemplatte/src/main/resources/docs");

    @Resource
    GeographyAssistant geographyAssistant;

    @Test
    public void testEasyRag() {
        Result<String> chat = geographyAssistant.chat("北京有什么人文？还要写出读取的是哪个文件，原文是什么");
        log.info("读取结果：{}",chat.content());
    }

}
