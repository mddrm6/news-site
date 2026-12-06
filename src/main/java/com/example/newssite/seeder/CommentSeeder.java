package com.example.newssite.seeder;

import com.example.newssite.entity.Article;
import com.example.newssite.entity.Comment;
import com.example.newssite.factory.CommentFactory;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class CommentSeeder implements CommandLineRunner {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final CommentFactory commentFactory;

    public CommentSeeder(ArticleRepository articleRepository, CommentRepository commentRepository, CommentFactory commentFactory) {
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
        this.commentFactory = commentFactory;
    }

    @Override
    public void run(String... args) {
        if (commentRepository.count() == 0) {
            List<Article> articles = articleRepository.findAll();
            List<Comment> comments = new ArrayList<>();
            Random random = new Random();

            for (Article article : articles) {
                int count = random.nextInt(4) + 1;
                for (int i = 0; i < count; i++) {
                    comments.add(commentFactory.make(article));
                }
            }
            commentRepository.saveAll(comments);
            System.out.println("Успешно добавлено " + comments.size() + " комментариев.");
        }
    }
}
