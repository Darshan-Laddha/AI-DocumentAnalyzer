package com.example.demo.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        // This stores the embeddings for your resume.pdf in RAM
        return new SimpleVectorStore(embeddingModel);
    }
}
