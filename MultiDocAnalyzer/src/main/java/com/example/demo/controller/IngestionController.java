package com.example.demo.controller;

import org.springframework.ai.chat.client.ChatClient;

import com.example.demo.service.IngestionService;

import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/api/analyzer")
@CrossOrigin(origins = "*")
public class IngestionController {

    private final ChatClient chatClient;
    private final IngestionService ingestionService;
	private final VectorStore vectorStore;

    public IngestionController(ChatClient.Builder builder, VectorStore vectorStore, IngestionService ingestionService) {
        this.ingestionService = ingestionService;
        this.chatClient = builder
            .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
            .build();
        this.vectorStore = vectorStore;
    }

    // This endpoint lets you ingest ANY file placed in your resources/documents folder
    @PostMapping("/ingest/{fileName:.+}")
    public String ingest(@PathVariable String fileName) {
        Resource resource = new ClassPathResource(fileName);
        ingestionService.ingest(resource);
        return "Process finished for: " + fileName;
    }

    @GetMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> ask(@RequestParam String query, @RequestParam String fileName) {
        
        // 1. Build the filter safely (No String Parsing)
        Filter.Expression filter = new FilterExpressionBuilder()
                .eq("file_name", fileName)
                .build();

        // 2. Pass the 'filter' object directly
        return chatClient.prompt()
            .user(query).options(OllamaOptions.builder()
                    .withModel("llama3.2")
                    .withNumCtx(8192)
                    .build())
            .advisors(new QuestionAnswerAdvisor(vectorStore, 
                SearchRequest.defaults().withTopK(1).withFilterExpression(filter)))
            .stream()
            .content().map(content -> ServerSentEvent.<String>builder()
                    .data(content)
                    .build())
            .onErrorReturn(ServerSentEvent.<String>builder()
                    .data("Error occurred during streaming.")
                    .build());
    }
}
