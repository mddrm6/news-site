package com.example.newssite.service;

import com.example.newssite.dto.NewArticleEvent;
import com.pusher.rest.Pusher;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PusherService {

    @Value("${pusher.app-id}")
    private String appId;

    @Value("${pusher.key}")
    private String key;

    @Value("${pusher.secret}")
    private String secret;

    @Value("${pusher.cluster}")
    private String cluster;

    private Pusher pusher;

    @PostConstruct
    public void init() {
        pusher = new Pusher(appId, key, secret);
        pusher.setCluster(cluster);
        pusher.setEncrypted(true);
    }

    public void broadcastNewArticle(NewArticleEvent event) {
        pusher.trigger("test", "NewArticleEvent", event);
    }
}