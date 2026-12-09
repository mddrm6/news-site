package com.example.newssite.service;

import com.example.newssite.command.DailyStatsCommand.TopArticle;
import com.example.newssite.entity.Article;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Value("${spring.mail.username}")
    private String moderatorEmail;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendNewArticleNotification(Article article) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromAddress, "NewsSite Robot");
            helper.setTo(moderatorEmail);
            helper.setSubject("Новая статья на сайте: " + article.getName());

            Context context = new Context();
            context.setVariable("article", article);

            String htmlContent = templateEngine.process("mail/new-article", context);
            
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Письмо о новой статье успешно отправлено на " + moderatorEmail);

        } catch (MessagingException e) {
            System.err.println("Ошибка при отправке почты: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Непредвиденная ошибка почты: " + e.getMessage());
        }
    }

    public void sendDailyStatsEmail(long totalViews, long newComments, List<TopArticle> topArticles) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromAddress, "NewsSite Statistics");
            helper.setTo(moderatorEmail);
            helper.setSubject("Статистика сайта за " + LocalDate.now());

            Context context = new Context();
            context.setVariable("totalViews", totalViews);
            context.setVariable("newComments", newComments);
            context.setVariable("topArticles", topArticles);
            context.setVariable("today", LocalDate.now());

            String html = templateEngine.process("mail/daily-stats", context);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Ошибка отправки статистики: " + e.getMessage());
        }
    }
}