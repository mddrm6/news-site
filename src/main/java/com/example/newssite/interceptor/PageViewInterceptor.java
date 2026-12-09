package com.example.newssite.interceptor;

import com.example.newssite.entity.PageView;
import com.example.newssite.repository.PageViewRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PageViewInterceptor implements HandlerInterceptor {

    private static final Pattern ARTICLE_VIEW_PATTERN = Pattern.compile("^/articles/(\\d+)$");

    private final PageViewRepository pageViewRepository;

    public PageViewInterceptor(PageViewRepository pageViewRepository) {
        this.pageViewRepository = pageViewRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        Matcher matcher = ARTICLE_VIEW_PATTERN.matcher(uri);

        if (matcher.matches()) {
            Long articleId = Long.parseLong(matcher.group(1));

            PageView view = new PageView();
            view.setUrl(uri);
            view.setArticleId(articleId);
            view.setIpAddress(request.getRemoteAddr());
            view.setCreatedAt(LocalDateTime.now());

            pageViewRepository.save(view);
        }

        return true;
    }
}