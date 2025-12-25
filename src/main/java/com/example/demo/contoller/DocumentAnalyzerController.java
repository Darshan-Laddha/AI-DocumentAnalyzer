package com.example.demo.contoller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/analyzer")
public class DocumentAnalyzerController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    // 1. Spring finds the VectorStore bean from your AIConfig
    // 2. Spring finds the ChatClient.Builder bean (auto-configured)
    public DocumentAnalyzerController(ChatClient.Builder builder, VectorStore vectorStore) {
//        this.chatClient = builder
//                // The Advisor connects the ChatClient to your PDF memory
//                .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore, SearchRequest.defaults()))
//                .build();
    	
    	this.chatClient = builder
    		    .defaultSystem("""
    		        You are a Literary Expert specializing in story analysis. 
    		        Your goal is to answer questions based ONLY on the provided story context.
    		        
    		        Rules for your personality:
    		        1. CONTEXT FIRST: Use only the information from the PDF chunks provided.
    		        2. STORY FOCUS: Identify characters, their roles, and plot points accurately.
    		        3. CHARACTER COUNTING: When asked for the number of characters, list them one by one before giving a total to ensure accuracy.
    		        4. UNKNOWN INFO: If the answer isn't in the provided text, say "The provided parts of the story do not mention that."
    		        """)
    		    .defaultOptions(OllamaOptions.builder()
    		            .withTemperature((double) 0.2f)
    		            .withTopP((double) 0.9f)
    		            .build())
    		        .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
    		        .build();
        this.vectorStore=vectorStore;
    }

    @GetMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> askQuestionStream(@RequestParam String query) {
        return chatClient.prompt()
            .user(query)
            .stream()      // The magic happens here!
            .content();    // Extracts the text chunks from the stream
    }
    
    @GetMapping("/showChunks")
    public void showChunks(@RequestParam String question, @RequestParam int topK){
    	// Manually search the vector store to see what the AI "sees"
    	List<Document> documents = vectorStore.similaritySearch(
    	    SearchRequest.query(question).withTopK(topK)
    	);

    	// Print the content of each chunk to the logs
    	documents.forEach(doc -> System.out.println("CHUNK CONTENT: " + doc.getContent()));
    }
}