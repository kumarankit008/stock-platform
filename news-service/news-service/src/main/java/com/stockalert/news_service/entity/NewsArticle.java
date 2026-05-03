package com.stockalert.news_service.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;

@Document(collection = "news_articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsArticle {

    @Id
    private String id;

    private String symbol;
    private String headline;
    private String url;
    private String source;
    private String summary;

    @Indexed(expireAfter = "24h")
    private LocalDateTime publishedAt;
}