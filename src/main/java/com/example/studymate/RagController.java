package com.example.studymate;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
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

    @GetMapping(value = "/ask", produces = "text/plain;charset=UTF-8")
    public String ask(@RequestParam("question") String question) {
        // Step 1: find the 4 chunks closest in meaning to the question
        List<Document> matches = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(4).similarityThreshold(0.5).build());

        if (matches.isEmpty()) {
            return "I could not find this in the uploaded documents.";
        }


        // Step 2: join their text into one context block
        String context = matches.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));

        // Step 3: ask the model to answer only from that context
        String answer = chatClient.prompt()
                .system(s -> s.text("""
                        Answer the question using only the context below.
                        If the answer is not in the context, say you could not
                        find it in the uploaded document.

                        Context:
                        {context}
                        """).param("context", context))
                .user(question)
                .call()
                .content();

        // Step 4: list which file and page each chunk came from
        Set<String> sources = new LinkedHashSet<>();
        for (Document d : matches) {
            Object file = d.getMetadata().getOrDefault("file_name", "unknown file");
            Object page = d.getMetadata().getOrDefault("page_number", "?");
            sources.add(file + ", page " + page);
        }

        return answer + "\n\nSources:\n- " + String.join("\n- ", sources);
    }
}