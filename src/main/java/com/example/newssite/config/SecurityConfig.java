package com.example.newssite.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/articles/new", "/articles/save", 
                     "/articles/*/edit", "/articles/*/update", "/articles/*/delete", 
                     "/articles/*",
                     "/comments/**").authenticated()
    
                .requestMatchers("/", "/about", "/contacts", "/articles", 
                                "/signin", "/register", "/login", 
                                "/css/**", "/images/**").permitAll()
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
            );

        return http.build();
    }
}