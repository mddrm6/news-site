package com.example.newssite.dto;

public class NewArticleEvent {
    private Long id;
    private String name;

    public NewArticleEvent(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}