package com.example.newssite.command;

import com.example.newssite.entity.Article;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.CommentRepository;
import com.example.newssite.repository.PageViewRepository;
import com.example.newssite.service.EmailService;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DailyStatsCommand {

    private final PageViewRepository pageViewRepository;
    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final EmailService emailService;

    public DailyStatsCommand(PageViewRepository pageViewRepository,
                             CommentRepository commentRepository,
                             ArticleRepository articleRepository,
                             EmailService emailService) {
        this.pageViewRepository = pageViewRepository;
        this.commentRepository = commentRepository;
        this.articleRepository = articleRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "0 * * * * *")
    public void sendDailyStats() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        long totalViews = pageViewRepository.countByArticleIdIsNotNullAndCreatedAtAfter(startOfDay);
        long newComments = commentRepository.countByCreatedAtAfter(startOfDay);

        if (totalViews == 0 && newComments == 0) { return; }

        // Топ-5 статей по просмотрам
        List<TopArticle> topArticles = new ArrayList<>();
        for (Object[] row : pageViewRepository.findTopArticlesSince(startOfDay, PageRequest.of(0, 5))) {
            Long articleId = (Long) row[0];
            Long count = (Long) row[1];
            String name = articleRepository.findById(articleId)
                    .map(Article::getName)
                    .orElse("(удалена)");
            topArticles.add(new TopArticle(articleId, name, count));
        }

        emailService.sendDailyStatsEmail(totalViews, newComments, topArticles);

        System.out.println("Ежедневная статистика отправлена: просмотров=" + totalViews
                + ", новых комментариев=" + newComments);
    }

    public record TopArticle(Long id, String name, long views) {}
}