package com.example.newssite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NewsSiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(NewsSiteApplication.class, args);
	}

}
