package com.example.newssite.dto.api;

import java.time.LocalDateTime;

public class ArticleListItemDto {
    private Long id;
    private String name;
    private String shortDesc;
    private String previewImage;
    private LocalDateTime date;

    public ArticleListItemDto(Long id, String name, String shortDesc, String previewImage, LocalDateTime date) {
        this.id = id; this.name = name; this.shortDesc = shortDesc;
        this.previewImage = previewImage; this.date = date;
    }
    
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getShortDesc() { return shortDesc; }
    public String getPreviewImage() { return previewImage; }
    public LocalDateTime getDate() { return date; }
}