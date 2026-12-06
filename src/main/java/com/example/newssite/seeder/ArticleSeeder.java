package com.example.newssite.seeder;

import com.example.newssite.entity.Article;
import com.example.newssite.factory.ArticleFactory;
import com.example.newssite.repository.ArticleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ArticleSeeder implements CommandLineRunner {

    private final ArticleRepository articleRepository;
    private final ArticleFactory articleFactory;

    public ArticleSeeder(ArticleRepository articleRepository, ArticleFactory articleFactory) {
        this.articleRepository = articleRepository;
        this.articleFactory = articleFactory;
    }

    @Override
    public void run(String... args) throws Exception {
        if (articleRepository.count() == 0) {
            System.out.println("База данных пуста. Генерируем фейковые новости...");
            
            List<Article> articles = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                articles.add(articleFactory.make());
            }
            
            articleRepository.saveAll(articles);
            System.out.println("Успешно добавлено " + articles.size() + " новостей.");
        } else {
            System.out.println("Новости уже есть в базе. Пропускаем генерацию.");
        }
    }
}