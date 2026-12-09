package com.example.newssite.controller;

import com.example.newssite.entity.Notification;
import com.example.newssite.repository.NotificationRepository;
import com.example.newssite.service.NotificationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    public NotificationController(NotificationRepository notificationRepository, NotificationService notificationService) {
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/open")
    public String open(@PathVariable Long id, Principal principal) {
        Notification notif = notificationRepository.findWithUserAndArticleById(id)
                .orElseThrow(() -> new IllegalArgumentException("Уведомление не найдено: " + id));

        if (!notif.getUser().getEmail().equals(principal.getName())) {
            throw new AccessDeniedException("Уведомление принадлежит другому пользователю");
        }

        notificationService.markAsRead(id);

        return "redirect:/articles/" + notif.getArticle().getId();
    }
}