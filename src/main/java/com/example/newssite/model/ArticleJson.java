package com.example.newssite.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ArticleJson {

    private String date;
    private String name;

    @JsonProperty("preview_image")
    private String previewImage;

    @JsonProperty("full_image")
    private String fullImage;

    @JsonProperty("shortDesc")
    private String shortDesc;

    private String desc;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPreviewImage() { return previewImage; }
    public void setPreviewImage(String previewImage) { this.previewImage = previewImage; }

    public String getFullImage() { return fullImage; }
    public void setFullImage(String fullImage) { this.fullImage = fullImage; }

    public String getShortDesc() { return shortDesc; }
    public void setShortDesc(String shortDesc) { this.shortDesc = shortDesc; }

    public String getDesc() { return desc; }
    public void setDesc(String desc) { this.desc = desc; }
}