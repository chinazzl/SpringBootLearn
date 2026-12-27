package org.template.config.ai;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.pgvector.DefaultMetadataStorageConfig;
import dev.langchain4j.store.embedding.pgvector.MetadataStorageMode;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: zhaolin
 * @Date: 2026/12/20
 * @Description: 向量配置
 **/
@Configuration
public class EmbeddingStoreConfig {

    private static final List<String> doc_paths = List.of(
      "src/main/resources/docs/"
    );



    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(@Qualifier("vectorDataSource") HikariDataSource vectorDataSource,
                                                      EmbeddingModel embeddingModel) {
        return PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(vectorDataSource)
                .table("document_embeddings")
                .dimension(embeddingModel.dimension())
                .metadataStorageConfig(DefaultMetadataStorageConfig.builder()
                        .storageMode(MetadataStorageMode.COMBINED_JSONB)
                        .columnDefinitions(java.util.List.of("metadata JSONB NULL"))
                        .build())
                .createTable(true)
                .build();
    }

    /**
     *
     不同场景的起步取值

     场景	               计量单位	maxSegmentSize	maxOverlapSize	调优重点
     精准问答 / FAQ	        token	250–400	            30–50	    分片短，减少无关上下文噪声
     通用技术文档 / Markdown	token	400–600	            50–100	    保留完整段落逻辑，兼顾召回
     长报告 / 制度汇编	        token	600–1000	        80–150	    避免跨段条件或例外条款被拆散
     不接分词器（纯字符）	     字符	800–1200	        100–200	    确保换算后不超过 Embedding 模型上限

     DocumentTransformer实现可以执行多种文档转换，例如：

     清洗：这涉及从Document的文本中去除不必要的噪声，可以节省令牌并减少干扰。
     过滤：完全排除特定的Document，使其不参与搜索。
     丰富：可以向Document添加附加信息，以潜在地改善搜索结果。
     摘要：可以对Document进行摘要，并将其简短摘要存储在Metadata中， 以便稍后包含在每个TextSegment（我们将在下面介绍）中，从而潜在地改善搜索。
     等等。
     在此阶段，还可以添加、修改或删除Metadata条目。
     * @param embeddingModel
     * @param embeddingStore
     * @return
     */
    @Bean
    public EmbeddingStoreIngestor embeddingStoreIngestor(EmbeddingModel embeddingModel,
                                                        EmbeddingStore<TextSegment> embeddingStore) {
        return EmbeddingStoreIngestor.builder()
                .documentSplitter(new SegmentExportSplitter())
                .documentTransformer(document -> {
                    // 返回 null 会被 Ingestor 当作“过滤掉该文档”，这里原样返回。
                    // metadata 的 file_name / absolute_directory_path 由 FileSystemDocumentLoader 写入。
                    return document;
                })
                // 生成向量之前，对每个片段做一次加工（改写文本、补充上下文、加 metadata，或者返回 null 过滤掉）。
                .textSegmentTransformer(segment -> TextSegment.from(
                        segment.metadata().getString(Document.FILE_NAME) + "\n" + segment.text(),
                        segment.metadata()))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
    }

    @Bean
    public ApplicationRunner initKnowledgeBase(EmbeddingStoreIngestor ingestor,
                                              @Qualifier("vectorDataSource") HikariDataSource vectorDataSource) {
        return args -> {
            try (Connection conn = vectorDataSource.getConnection();
                 var stmt = conn.createStatement();
                 var rs = stmt.executeQuery("SELECT count(*) FROM document_embeddings")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
            List<Document> documents = new ArrayList<>();
            PathMatcher pathMatcher = FileSystems.getDefault().getPathMatcher("glob:**.txt");
            for (String docPath : doc_paths) {
                documents.addAll(FileSystemDocumentLoader.loadDocumentsRecursively(docPath, pathMatcher));
            }
            ingestor.ingest(documents);
        };
    }

}
