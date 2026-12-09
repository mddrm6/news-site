package com.example.newssite.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/about", "/contacts", "/articles", 
                                 "/signin", "/register", "/login", 
                                 "/css/**", "/images/**", "/build/**").permitAll()
                .requestMatchers("/notifications/**").authenticated()
                .requestMatchers("/moderation/**").hasRole("MODERATOR")

                .requestMatchers(HttpMethod.POST, "/api/register", "/api/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/articles").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/articles/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/articles").hasRole("MODERATOR")
                .requestMatchers(HttpMethod.PUT, "/api/articles/*").hasRole("MODERATOR")
                .requestMatchers(HttpMethod.DELETE, "/api/articles/*").hasRole("MODERATOR")
                .requestMatchers("/api/**").authenticated()

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")          
                .loginProcessingUrl("/login") 
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")         
                .logoutSuccessUrl("/")        
                .invalidateHttpSession(true)  
                .deleteCookies("JSESSIONID") 
                .clearAuthentication(true)  
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> {
                    if (req.getRequestURI().startsWith("/api/")) {
                        res.setStatus(401);
                        res.setContentType("application/json;charset=UTF-8");
                        res.getWriter().write("{\"error\":\"Требуется авторизация\"}");
                    } else {
                        res.sendRedirect("/login");
                    }
                })
                .accessDeniedHandler((req, res, e) -> {
                    if (req.getRequestURI().startsWith("/api/")) {
                        res.setStatus(403);
                        res.setContentType("application/json;charset=UTF-8");
                        res.getWriter().write("{\"error\":\"Доступ запрещён\"}");
                    } else {
                        req.getRequestDispatcher("/error/403").forward(req, res);
                    }
                })
            );

        return http.build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            request.getRequestDispatcher("/error/403").forward(request, response);
        };
    }
}