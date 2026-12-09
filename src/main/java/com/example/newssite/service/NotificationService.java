package com.example.newssite.service;

import com.example.newssite.entity.Article;
import com.example.newssite.entity.Notification;
import com.example.newssite.entity.User;
import com.example.newssite.repository.NotificationRepository;
import com.example.newssite.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public void notifyReadersAboutNewArticle(Article article, String excludeEmail) {
        List<User> readers = userRepository.findByRolesName("ROLE_READER");

        for (User reader : readers) {
            if (reader.getEmail().equals(excludeEmail)) {
                continue;
            }
            Notification notif = new Notification();
            notif.setUser(reader);
            notif.setArticle(article);
            notif.setMessage("Добавлена новая статья: " + article.getName());
            notif.setCreatedAt(LocalDateTime.now());
            notificationRepository.save(notif);
        }
        System.out.println("Создано уведомлений для читателей: " + readers.size());
    }

    public void markAsRead(Long id) {
        Notification notif = notificationRepository.findById(id).orElseThrow();
        if (notif.getReadAt() == null) {
            notif.setReadAt(LocalDateTime.now());
            notificationRepository.save(notif);
        }
    }
}