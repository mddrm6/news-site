package com.example.newssite.controller;

import com.example.newssite.model.ArticleJson;
import com.example.newssite.repository.ArticleRepository;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Controller
public class MainController {

    private final ArticleRepository articleRepository;

    public MainController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    private final ObjectMapper objectMapper = new ObjectMapper();
    private List<ArticleJson> articles;

    @PostConstruct
    public void init() throws IOException {
        try (InputStream inputStream = new ClassPathResource("articles.json").getInputStream()) {
            articles = objectMapper.readValue(inputStream, new TypeReference<List<ArticleJson>>() {});
        }
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "Главная");
        model.addAttribute("articles", 
            articleRepository.findAll(PageRequest.of(0, 3, Sort.by("date").descending())).getContent());
        return "index";
    }

    @GetMapping("/gallery/{id}")
    public String gallery(@PathVariable int id, Model model) {
        if (id >= 0 && id < articles.size()) {
            model.addAttribute("title", "Галерея");
            model.addAttribute("article", articles.get(id));
        } else {
            return "redirect:/";
        }
        return "gallery";
    }
}