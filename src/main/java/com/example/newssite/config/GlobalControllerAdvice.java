package com.example.newssite.config;

import com.example.newssite.entity.Notification;
import com.example.newssite.repository.NotificationRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final NotificationRepository notificationRepository;

    public GlobalControllerAdvice(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @ModelAttribute
    public void addUnreadNotifications(Model model, Principal principal) {
        if (principal == null) {
            model.addAttribute("unreadNotifications", Collections.emptyList());
            model.addAttribute("unreadNotificationsCount", 0L);
            return;
        }

        List<Notification> unread = notificationRepository
                .findByUserEmailAndReadAtIsNullOrderByCreatedAtDesc(principal.getName());
        model.addAttribute("unreadNotifications", unread);
        model.addAttribute("unreadNotificationsCount", (long) unread.size());
    }
}