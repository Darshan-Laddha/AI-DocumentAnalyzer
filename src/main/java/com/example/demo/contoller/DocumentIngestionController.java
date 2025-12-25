package com.example.demo.contoller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.DocumentService;

@RestController
@RequestMapping("/api/ingestion")
public class DocumentIngestionController {

    private final DocumentService documentService;

    public DocumentIngestionController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/load-local-resume")
    public ResponseEntity<String> loadLocalResume() {
        try {
            documentService.loadInternalResume();
            return ResponseEntity.ok("Internal resume.pdf has been split, embedded, and stored in memory.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error loading local file: " + e.getMessage());
        }
    }
}