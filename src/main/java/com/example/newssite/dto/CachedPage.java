package com.example.newssite.dto;

import java.util.List;

public class CachedPage<T> {
    private List<T> content;
    private int number;      
    private int totalPages;
    private long totalElements;

    public CachedPage() {}
    public CachedPage(List<T> content, int number, int totalPages, long totalElements) {
        this.content = content;
        this.number = number;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
    }

    public List<T> getContent() { return content; }
    public void setContent(List<T> content) { this.content = content; }
    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
}