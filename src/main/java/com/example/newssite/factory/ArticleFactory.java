package com.example.newssite.factory;

import com.example.newssite.entity.Article;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ArticleFactory {

    private final Faker faker = new Faker();

    public Article make() {
        Article article = new Article();
        
        article.setName(faker.lorem().sentence(5));
        
        article.setDescription(faker.lorem().paragraph(5));
        article.setShortDesc(faker.lorem().sentence(10));
        
        String[] previews = {"preview.jpg", "preview_2.jpg"};
        String[] fulls = {"full.jpeg", "full_2.jpeg"};
        article.setPreviewImage(previews[faker.number().numberBetween(0, 2)]);
        article.setFullImage(fulls[faker.number().numberBetween(0, 2)]);
        
        article.setDate(LocalDateTime.now().minusDays(faker.number().numberBetween(0, 365)));
        
        return article;
    }
}