package com.example.demo.service;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    // This looks into src/main/resources/resume.pdf
    @Value("classpath:alice_in_wonderland.pdf")
    private Resource resumeResource;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void loadInternalResume() {
        if (!resumeResource.exists()) {
            throw new RuntimeException("resume.pdf not found in src/main/resources");
        }

        // 1. EXTRACT
        PagePdfDocumentReader reader = new PagePdfDocumentReader(resumeResource);
        List<Document> pages = reader.get();

        // 2. TRANSFORM (Splitting)
        TokenTextSplitter splitter = new TokenTextSplitter(600, 200, 5, 10000, true);
        List<Document> chunks = splitter.apply(pages);

        // 3. LOAD (Embeddings created via Ollama here)
        vectorStore.accept(chunks);
    }
}
