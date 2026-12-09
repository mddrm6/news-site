package com.example.newssite.dto.api;

import java.time.LocalDateTime;

public class CommentDto {
    private Long id;
    private String author;
    private String text;
    private LocalDateTime createdAt;

    public CommentDto(Long id, String author, String text, LocalDateTime createdAt) {
        this.id = id; this.author = author; this.text = text; this.createdAt = createdAt;
    }
    
    public Long getId() { return id; }
    public String getAuthor() { return author; }
    public String getText() { return text; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}