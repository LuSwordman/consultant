package com.zzy.consultant.config;


import com.zzy.consultant.service.RedisChatMemoryService;
import com.zzy.consultant.utils.FileConvert;
import dev.langchain4j.community.store.embedding.redis.RedisEmbeddingStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CommonConfig {

    @Autowired
    private RedisChatMemoryService redisChatMemoryStore;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private FileConvert fileConvert;

    @Autowired
    private RedisEmbeddingStore redisEmbeddingStore;

//
//    public RedisEmbeddingStore redisEmbeddingStore() {
//        return RedisEmbeddingStore.builder()
//                .host("localhost")
//                .port(6379)
//                .indexName("my-index")
//                .build();
//    }


    /**
     * 会话记忆对象
     * @return
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return new ChatMemoryProvider() {
            @Override
            public ChatMemory get(Object memoryId) {
                return MessageWindowChatMemory.builder()
                        .id(memoryId) // 会话记忆的 ID
                        .maxMessages(500)
                        .chatMemoryStore(redisChatMemoryStore)  // 使用 Redis 作为会话记忆存储
                        .build();
            }
        };
    }

    @Bean
    public EmbeddingStore store() {


        // 1. 文档加载器  加载成一个Document对象  ApacheTikaDocumentParser文档解析器
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("content", new ApacheTikaDocumentParser());

        // 2. 创建文本分割器 使用递归分割器 段落 行 句子 词并且指定chunk大小,重叠字符
        DocumentSplitter splitter = DocumentSplitters.recursive(500, 100);




        // 4. 创建 EmbeddingStoreIngestor
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingStore(redisEmbeddingStore) // 3. 创建 EmbeddingStore
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .build();


        // 5. 对每个 Document 进行分割并批量 ingest
        int documentCount = documents.size();
        for (Document doc : documents) {
            List<TextSegment> textSegmentList = splitter.split(doc);// 注意：split 之后仍然是 List<Document> 类型！
            List<Document> chunks = new FileConvert().convertToDocuments(textSegmentList);
            System.err.println("文段数量chunk:" + chunks.size() + "文档总数:" + documentCount);
            int batchSize = 10;
            for (int i = 0; i < chunks.size(); i += batchSize) {
                System.err.println("开始处理chunk批次:" + i/10);
                int end = Math.min(i + batchSize, chunks.size());
                List<Document> batch = chunks.subList(i, end);
                ingestor.ingest(batch);  // 正确传入 List<Document>
            }
        }

        return redisEmbeddingStore;
    }


    @Bean
    public ContentRetriever contentRetriever() {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(redisEmbeddingStore)
                .maxResults(3)
                .minScore(0.5)
                .build();
    }
}
