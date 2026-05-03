package com.stockalert.news_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class NewsServiceApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		System.out.println("MONGODB URI: " +
				System.getProperty("spring.data.mongodb.uri",
						System.getenv("SPRING_DATA_MONGODB_URI")));
		SpringApplication.run(NewsServiceApplication.class, args);
	}
}