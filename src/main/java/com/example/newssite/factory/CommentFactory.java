package com.example.newssite.factory;

import com.example.newssite.entity.Article;
import com.example.newssite.entity.Comment;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CommentFactory {

    private final Faker faker = new Faker();

    public Comment make(Article article) {
        Comment comment = new Comment();
        comment.setAuthor(faker.name().fullName());
        comment.setText(faker.lorem().sentence(8));
        comment.setCreatedAt(LocalDateTime.now().minusHours(faker.number().numberBetween(1, 48)));
        comment.setArticle(article);
        return comment;
    }
}
