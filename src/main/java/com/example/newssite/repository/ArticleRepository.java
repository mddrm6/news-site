package com.example.newssite.repository;

import com.example.newssite.entity.Article;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    @EntityGraph(attributePaths = {"comments", "comments.user"})
    Optional<Article> findWithCommentsById(Long id);
}
