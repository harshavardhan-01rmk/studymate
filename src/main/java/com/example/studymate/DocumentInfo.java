package com.example.studymate;

import jakarta.persistence.*;

@Entity
@Table(name = "documents")
public class DocumentInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    public DocumentInfo() {
    }

    public DocumentInfo(String fileName) {
        this.fileName = fileName;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }
}