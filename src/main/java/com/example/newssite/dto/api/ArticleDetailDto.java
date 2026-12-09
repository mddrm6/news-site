package com.example.newssite.dto.api;

import java.time.LocalDateTime;
import java.util.List;

public class ArticleDetailDto {
    private Long id;
    private String name;
    private String description;
    private String shortDesc;
    private String previewImage;
    private String fullImage;
    private LocalDateTime date;
    private List<CommentDto> comments;

    public ArticleDetailDto(Long id, String name, String description, String shortDesc,
                            String previewImage, String fullImage, LocalDateTime date,
                            List<CommentDto> comments) {
        this.id = id; this.name = name; this.description = description;
        this.shortDesc = shortDesc; this.previewImage = previewImage;
        this.fullImage = fullImage; this.date = date; this.comments = comments;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getShortDesc() { return shortDesc; }
    public String getPreviewImage() { return previewImage; }
    public String getFullImage() { return fullImage; }
    public LocalDateTime getDate() { return date; }
    public List<CommentDto> getComments() { return comments; }
}