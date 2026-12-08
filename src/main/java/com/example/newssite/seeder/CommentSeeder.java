package com.example.newssite.seeder;

import com.example.newssite.entity.Article;
import com.example.newssite.entity.Comment;
import com.example.newssite.entity.User;
import com.example.newssite.factory.CommentFactory;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import com.example.newssite.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Order(2)
public class CommentSeeder implements CommandLineRunner {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final CommentFactory commentFactory;

    public CommentSeeder(ArticleRepository articleRepository, CommentRepository commentRepository, UserRepository userRepository, CommentFactory commentFactory) {
        this.articleRepository = articleRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.commentFactory = commentFactory;
    }

    @Override
    public void run(String... args) {
        if (commentRepository.count() == 0) {
            List<Article> articles = articleRepository.findAll();
            List<User> users = userRepository.findAll();
            List<Comment> comments = new ArrayList<>();
            Random random = new Random();

            if (users.isEmpty()) return;

            for (Article article : articles) {
                int count = random.nextInt(4) + 1;
                for (int i = 0; i < count; i++) {
                    Comment c = commentFactory.make(article);
                    
                    User randomUser = users.get(random.nextInt(users.size()));
                    c.setUser(randomUser);
                    c.setAuthor(randomUser.getName());
                    c.setIsApproved(random.nextBoolean());
                    comments.add(c);
                }
            }
            commentRepository.saveAll(comments);
            System.out.println("Успешно добавлено " + comments.size() + " комментариев.");
        } else {
            List<Comment> existingComments = commentRepository.findAll();
            userRepository.findByEmail("reader@newssite.ru").ifPresent(reader -> {
                for (Comment c : existingComments) {
                    if (c.getUser() == null) {
                        c.setUser(reader);
                        c.setAuthor(reader.getName());
                        commentRepository.save(c);
                    }
                }
            });
        }
    }
}
