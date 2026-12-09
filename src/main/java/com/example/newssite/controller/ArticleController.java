package com.example.newssite.controller;

import com.example.newssite.dto.CachedPage;
import com.example.newssite.entity.Article;
import com.example.newssite.entity.Job;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import com.example.newssite.repository.JobRepository;
import com.example.newssite.service.CacheService;
import com.example.newssite.service.NotificationService;

import jakarta.validation.Valid;
import tools.jackson.core.type.TypeReference;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final JobRepository jobRepository;
    private final NotificationService notificationService;
    private final CacheService cacheService;

    public ArticleController(ArticleRepository articleRepository, 
                             CommentRepository commentRepository, 
                             JobRepository jobRepository, 
                             NotificationService notificationService, 
                             CacheService cacheService) {
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
        this.jobRepository = jobRepository;
        this.notificationService = notificationService;
        this.cacheService = cacheService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        String cacheKey = "articles_page_" + page;

        CachedPage<Article> cachedPage = cacheService.remember(
                cacheKey,
                Duration.ofMinutes(10),                     
                new TypeReference<CachedPage<Article>>() {},
                () -> {
                    Page<Article> articlePage = articleRepository.findAll(
                            PageRequest.of(page, 5, Sort.by("date").descending())
                    );
                    return new CachedPage<>(
                            articlePage.getContent(),
                            articlePage.getNumber(),
                            articlePage.getTotalPages(),
                            articlePage.getTotalElements()
                    );
                }
        );

        model.addAttribute("title", "Все новости");
        model.addAttribute("articles", cachedPage);
        return "articles/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {        
        String cacheKey = "article_" + id;

        Article article = cacheService.rememberForever(
                cacheKey,
                new TypeReference<Article>() {},
                () -> {
                    Article a = articleRepository.findWithCommentsById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Новость не найдена: " + id));
                    a.setApprovedComments(commentRepository
                            .findByArticleIdAndIsApprovedTrueOrderByCreatedAtDesc(id));
                    return a;
                }
        );

        model.addAttribute("title", article.getName());
        model.addAttribute("article", article);
        model.addAttribute("comments", article.getApprovedComments());
        return "gallery";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("title", "Добавить новость");
        model.addAttribute("article", new Article());
        return "articles/form";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("article") Article article,
                       BindingResult bindingResult, Model model, Principal principal) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Добавить новость");
            return "articles/form"; 
        }

        if (article.getDate() == null) {
            article.setDate(LocalDateTime.now());
        }

        Article savedArticle = articleRepository.save(article);
        
        Job job = new Job();
        job.setArticleId(savedArticle.getId());
        job.setStatus("PENDING");
        job.setCreatedAt(LocalDateTime.now());
        jobRepository.save(job);

        System.out.println("Задача на отправку письма для статьи #" + savedArticle.getId() + " добавлена в очередь.");

        notificationService.notifyReadersAboutNewArticle(savedArticle, principal.getName());

        cacheService.forgetByPrefix("articles_page_");

        return "redirect:/articles";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Новость не найдена: " + id));
        model.addAttribute("title", "Редактировать новость");
        model.addAttribute("article", article);
        return "articles/form";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("article") Article article,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Редактировать новость");
            return "articles/form";
        }
        
        Article existing = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Новость не найдена: " + id));
        
        existing.setName(article.getName());
        existing.setShortDesc(article.getShortDesc());
        existing.setDescription(article.getDescription());

        if (existing.getDate() == null) {
            existing.setDate(LocalDateTime.now());
        }
        
        articleRepository.save(existing);

        cacheService.flush();

        return "redirect:/articles";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        articleRepository.deleteById(id);

        cacheService.flush();

        return "redirect:/articles";
    }
}