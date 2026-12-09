package com.example.newssite.repository;

import com.example.newssite.entity.Notification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @EntityGraph(attributePaths = {"article"})
    List<Notification> findByUserEmailAndReadAtIsNullOrderByCreatedAtDesc(String email);

    long countByUserEmailAndReadAtIsNull(String email);

    @EntityGraph(attributePaths = {"user", "article"})
    Optional<Notification> findWithUserAndArticleById(Long id);
}