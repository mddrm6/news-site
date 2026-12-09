package com.example.newssite.controller;

import com.example.newssite.entity.Article;
import com.example.newssite.entity.Comment;
import com.example.newssite.entity.User;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import com.example.newssite.repository.UserRepository;
import com.example.newssite.service.CacheService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
     private final UserRepository userRepository;
     private final CacheService cacheService;

    public CommentController(CommentRepository commentRepository, 
                             ArticleRepository articleRepository, 
                             UserRepository userRepository,
                             CacheService cacheService) {
        this.commentRepository = commentRepository;
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.cacheService = cacheService;
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create/{articleId}")
    public String create(@PathVariable Long articleId,
                         @Valid @ModelAttribute("comment") Comment comment,
                         BindingResult bindingResult, Principal principal) {
        if (bindingResult.hasErrors()) {
            return "redirect:/articles/" + articleId + "?error";
        }

        Article article = articleRepository.findById(articleId).orElseThrow();
        User currentUser = userRepository.findByEmail(principal.getName()).orElseThrow();

        comment.setArticle(article);
        comment.setUser(currentUser);   
        comment.setAuthor(currentUser.getName());
        comment.setCreatedAt(LocalDateTime.now());
        comment.setIsApproved(false);

        commentRepository.save(comment);

        cacheService.forget("article_" + articleId);

        return "redirect:/articles/" + articleId + "?pending";
    }

    @PreAuthorize("hasRole('MODERATOR') or @commentSecurity.isAuthor(#id, authentication.name)")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Comment comment = commentRepository.findById(id).orElseThrow();
        model.addAttribute("title", "Редактировать комментарий");
        model.addAttribute("comment", comment);
        return "comments/edit";
    }

    @PreAuthorize("hasRole('MODERATOR') or @commentSecurity.isAuthor(#id, authentication.name)")
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("comment") Comment comment,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Редактировать комментарий");
            return "comments/edit";
        }
        Comment existing = commentRepository.findById(id).orElseThrow();
        existing.setAuthor(comment.getAuthor());
        existing.setText(comment.getText());
        commentRepository.save(existing);

        cacheService.forget("article_" + comment.getArticle().getId());

        return "redirect:/articles/" + existing.getArticle().getId();
    }

    @PreAuthorize("hasRole('MODERATOR') or @commentSecurity.isAuthor(#id, authentication.name)")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        Comment comment = commentRepository.findById(id).orElseThrow();
        Long articleId = comment.getArticle().getId();
        commentRepository.delete(comment);

        cacheService.forget("article_" + articleId);

        return "redirect:/articles/" + articleId;
    }
}
