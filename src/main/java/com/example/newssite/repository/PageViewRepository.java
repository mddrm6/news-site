package com.example.newssite.repository;

import com.example.newssite.entity.PageView;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PageViewRepository extends JpaRepository<PageView, Long> {

    long countByArticleIdIsNotNullAndCreatedAtAfter(LocalDateTime start);

    @Query("""
            SELECT p.articleId, COUNT(p)
            FROM PageView p
            WHERE p.articleId IS NOT NULL AND p.createdAt >= :start
            GROUP BY p.articleId
            ORDER BY COUNT(p) DESC
            """)
    List<Object[]> findTopArticlesSince(@Param("start") LocalDateTime start, Pageable pageable);
}