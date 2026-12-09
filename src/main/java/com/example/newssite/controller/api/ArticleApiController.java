package com.example.newssite.controller.api;

import com.example.newssite.dto.api.ArticleDetailDto;
import com.example.newssite.dto.api.ArticleListItemDto;
import com.example.newssite.dto.api.CommentDto;
import com.example.newssite.entity.Article;
import com.example.newssite.entity.Comment;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
public class ArticleApiController {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;

    public ArticleApiController(ArticleRepository articleRepository, CommentRepository commentRepository) {
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
    }

    @GetMapping
    public ResponseEntity<?> index(@RequestParam(defaultValue = "0") int page) {
        Page<Article> result = articleRepository.findAll(
                PageRequest.of(page, 5, Sort.by("date").descending()));

        List<ArticleListItemDto> items = result.getContent().stream()
                .map(a -> new ArticleListItemDto(a.getId(), a.getName(), a.getShortDesc(),
                        a.getPreviewImage(), a.getDate()))
                .toList();

        return ResponseEntity.ok(Map.of(
                "content", items,
                "page", result.getNumber(),
                "totalPages", result.getTotalPages(),
                "totalElements", result.getTotalElements()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Article a = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Статья не найдена"));

        List<Comment> comments = commentRepository
                .findByArticleIdAndIsApprovedTrueOrderByCreatedAtDesc(id);

        List<CommentDto> commentDtos = comments.stream()
                .map(c -> new CommentDto(c.getId(),
                        c.getUser() != null ? c.getUser().getName() : c.getAuthor(),
                        c.getText(), c.getCreatedAt()))
                .toList();

        return ResponseEntity.ok(new ArticleDetailDto(
                a.getId(), a.getName(), a.getDescription(), a.getShortDesc(),
                a.getPreviewImage(), a.getFullImage(), a.getDate(), commentDtos));
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping
    public ResponseEntity<?> store(@Valid @RequestBody Article article, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Ошибка валидации",
                    "fields", result.getFieldErrors().stream()
                            .map(e -> Map.of("field", e.getField(), "message", e.getDefaultMessage()))
                            .toList()
            ));
        }
        if (article.getDate() == null) article.setDate(LocalDateTime.now());
        Article saved = articleRepository.save(article);
        return ResponseEntity.status(201).body(Map.of(
                "message", "Статья создана",
                "id", saved.getId()
        ));
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Article article,
                                    BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Ошибка валидации",
                    "fields", result.getFieldErrors().stream()
                            .map(e -> Map.of("field", e.getField(), "message", e.getDefaultMessage()))
                            .toList()
            ));
        }
        Article existing = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Статья не найдена"));
        existing.setName(article.getName());
        existing.setShortDesc(article.getShortDesc());
        existing.setDescription(article.getDescription());
        articleRepository.save(existing);
        return ResponseEntity.ok(Map.of("message", "Статья обновлена"));
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> destroy(@PathVariable Long id) {
        if (!articleRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Статья не найдена"));
        }
        articleRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Статья удалена"));
    }
}