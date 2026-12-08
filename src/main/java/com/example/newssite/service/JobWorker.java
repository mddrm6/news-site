package com.example.newssite.service;

import com.example.newssite.dto.NewArticleEvent;
import com.example.newssite.entity.Article;
import com.example.newssite.entity.Job;
import com.example.newssite.repository.ArticleRepository;
import com.example.newssite.repository.JobRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class JobWorker {

    private final JobRepository jobRepository;
    private final ArticleRepository articleRepository;
    private final EmailService emailService;
    private final PusherService pusherService;

    public JobWorker(JobRepository jobRepository, ArticleRepository articleRepository, EmailService emailService, PusherService pusherService) {
        this.jobRepository = jobRepository;
        this.articleRepository = articleRepository;
        this.emailService = emailService;
        this.pusherService = pusherService;
    }

    @Scheduled(fixedDelay = 5000)
    public void processQueue() {
        List<Job> pendingJobs = jobRepository.findByStatus("PENDING");
        
        if (!pendingJobs.isEmpty()) {
            System.out.println("Воркер: Найдено задач в очереди: " + pendingJobs.size());
        }

        for (Job job : pendingJobs) {
            try {
                Article article = articleRepository.findById(job.getArticleId())
                        .orElseThrow(() -> new RuntimeException("Статья не найдена: " + job.getArticleId()));

                emailService.sendNewArticleNotification(article);

                pusherService.broadcastNewArticle(new NewArticleEvent(article.getId(), article.getName()));
                System.out.println("Воркер: Пуш-уведомление отправлено.");

                job.setStatus("DONE");
                job.setProcessedAt(LocalDateTime.now());
                System.out.println("Воркер: Задача #" + job.getId() + " успешно выполнена.");

            } catch (Exception e) {
                job.setStatus("FAILED");
                job.setErrorText(e.getMessage());
                job.setProcessedAt(LocalDateTime.now());
                System.err.println("Воркер: Ошибка в задаче #" + job.getId() + ": " + e.getMessage());
            }
            
            jobRepository.save(job);
        }
    }
}