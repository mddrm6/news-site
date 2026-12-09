package com.example.newssite.repository;

import com.example.newssite.entity.CacheEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CacheRepository extends JpaRepository<CacheEntry, Long> {
    Optional<CacheEntry> findByKey(String key);

    void deleteByKey(String key);
    
    void deleteByKeyStartingWith(String prefix);
}