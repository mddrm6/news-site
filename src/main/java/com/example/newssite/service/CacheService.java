package com.example.newssite.service;

import com.example.newssite.entity.CacheEntry;
import com.example.newssite.repository.CacheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@Transactional
public class CacheService {

    private final CacheRepository cacheRepository;
    private final ObjectMapper objectMapper;

    public CacheService(CacheRepository cacheRepository, ObjectMapper objectMapper) {
        this.cacheRepository = cacheRepository;
        this.objectMapper = objectMapper;
    }

    public <T> T remember(String key, Duration ttl, TypeReference<T> type, Supplier<T> fallback) {
        Optional<CacheEntry> cached = cacheRepository.findByKey(key);

        if (cached.isPresent()) {
            CacheEntry entry = cached.get();
            if (entry.isExpired()) {
                cacheRepository.delete(entry);
            } else {
                return objectMapper.readValue(entry.getValue(), type);
            }
        }

        T value = fallback.get();
        save(key, value, LocalDateTime.now().plus(ttl));
        return value;
    }

    public <T> T rememberForever(String key, TypeReference<T> type, Supplier<T> fallback) {
        Optional<CacheEntry> cached = cacheRepository.findByKey(key);
        if (cached.isPresent()) {
            return objectMapper.readValue(cached.get().getValue(), type);
        }

        T value = fallback.get();
        save(key, value, null); 
        return value;
    }

    public void forget(String key) {
        cacheRepository.deleteByKey(key);
    }

    public void forgetByPrefix(String prefix) {
        cacheRepository.deleteByKeyStartingWith(prefix);
    }

    public void flush() {
        cacheRepository.deleteAll();
    }

    private void save(String key, Object value, LocalDateTime expiration) {
        String json = objectMapper.writeValueAsString(value);
        CacheEntry entry = cacheRepository.findByKey(key).orElseGet(CacheEntry::new);
        entry.setKey(key);
        entry.setValue(json);
        entry.setExpiration(expiration);
        cacheRepository.save(entry);
    }
}