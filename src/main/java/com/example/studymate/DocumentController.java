package com.example.studymate;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class DocumentController {

    private final DocumentRepository repository;

    public DocumentController(DocumentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/documents/add")
    public DocumentInfo add(@RequestParam("name") String name) {
        return repository.save(new DocumentInfo(name));
    }

    @GetMapping("/documents")
    public List<DocumentInfo> list() {
        return repository.findAll();
    }
}