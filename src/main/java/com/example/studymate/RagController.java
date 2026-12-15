package com.example.studymate;

import java.io.IOException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final DocumentRepository repository;

    public RagController(ChatClient.Builder builder, VectorStore vectorStore,
                         DocumentRepository repository) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
        this.repository = repository;
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        var reader = new PagePdfDocumentReader(file.getResource());
        var splitter = TokenTextSplitter.builder().build();
        var chunks = splitter.apply(reader.get());

        vectorStore.add(chunks);
        repository.save(new DocumentInfo(file.getOriginalFilename()));

        return "Stored " + chunks.size() + " chunks";
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("question") String question) {
        return chatClient.prompt()
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .user(question)
                .call()
                .content();
    }
}