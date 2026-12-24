package org.template.config.ai;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.pgvector.DefaultMetadataStorageConfig;
import dev.langchain4j.store.embedding.pgvector.MetadataStorageMode;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * @author: zhaolin
 * @Date: 2026/12/20
 * @Description: 向量配置
 **/
@Configuration
public class EmbeddingStoreConfig {

    @Bean(destroyMethod = "close")
    @Qualifier("vectorDataSource")
    public HikariDataSource vectorDataSource(Environment env) {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.postgresql.Driver");
        config.setJdbcUrl(env.getProperty("spring.vector-datasource.jdbc-url"));
        config.setUsername(env.getProperty("spring.vector-datasource.username", ""));
        config.setPassword(env.getProperty("spring.vector-datasource.password", ""));
        config.setPoolName(env.getProperty("spring.vector-datasource.hikari.pool-name", "VectorHikariCP"));
        config.setMaximumPoolSize(env.getProperty("spring.vector-datasource.hikari.maximum-pool-size", Integer.class, 5));
        return new HikariDataSource(config);
    }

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

    @Bean
    public EmbeddingStoreIngestor embeddingStoreIngestor(EmbeddingModel embeddingModel,
                                                        EmbeddingStore<TextSegment> embeddingStore) {
        return EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
    }

}
