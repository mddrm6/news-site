package com.example.newssite.controller;

import com.example.newssite.entity.Article;
import com.example.newssite.repository.ArticleRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleRepository articleRepository;

    public ArticleController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @GetMapping
    public String list(Model model) {
        List<Article> articles = articleRepository.findAll();
        model.addAttribute("title", "Все новости");
        model.addAttribute("articles", articles);
        return "articles/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Новость не найдена: " + id));
        
        model.addAttribute("title", article.getName());
        model.addAttribute("article", article);
        return "gallery";
    }
}