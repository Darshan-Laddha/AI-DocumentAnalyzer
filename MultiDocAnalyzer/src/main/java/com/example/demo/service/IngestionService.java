package com.example.demo.service;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
@Service
public class IngestionService {

    private final VectorStore vectorStore;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest(Resource pdfResource) {
    	    	
    	String fileName = pdfResource.getFilename();
    	
        // 1. Get filename dynamically from the resource
    	Filter.Expression filter = new FilterExpressionBuilder()
    	        .eq("file_name", fileName)
    	        .build();
        
        // 2. Dynamic check: Is THIS specific file already in PGVector?
        List<Document> existing = vectorStore.similaritySearch(
            SearchRequest.query("check_presence")
                .withTopK(1)
                .withFilterExpression(filter)
        );

        if (existing.isEmpty()) {
            System.out.println("📂 New file detected: " + fileName + ". Starting ingestion...");
            
            var config = PdfDocumentReaderConfig.builder().build();
            PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource, config);
            
            TokenTextSplitter splitter = new TokenTextSplitter(500, 200, 5, 10000, true);
            
            // Spring AI automatically adds 'file_name' to metadata during reader.get()
            vectorStore.accept(splitter.apply(reader.get()));
            
            System.out.println("✅ Ingested " + fileName + " successfully.");
        } else {
            System.out.println("⏭️ " + fileName + " is already in the database. Skipping.");
        }
    }
}
