package com.example.newssite.repository;

import com.example.newssite.entity.Comment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByArticleIdAndIsApprovedTrueOrderByCreatedAtDesc(Long articleId);

    @EntityGraph(attributePaths = {"article", "user"})
    List<Comment> findByIsApprovedFalseOrderByCreatedAtDesc();

    long countByCreatedAtAfter(LocalDateTime start);
}
