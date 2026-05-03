package com.stockalert.news_service.service;

import com.stockalert.news_service.entity.NewsArticle;
import com.stockalert.news_service.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsPollerService {

    private final NewsRepository newsRepository;

    @Value("${news.poll.symbols}")
    private String symbolsConfig;

    @Scheduled(fixedRateString = "${news.poll.interval}")
    public void pollNews() {
        String[] symbols = symbolsConfig.split(",");
        for (String symbol : symbols) {
            List<NewsArticle> articles = generateMockNews(symbol);
            for (NewsArticle article : articles) {
                if (newsRepository.findByUrl(article.getUrl()).isEmpty()) {
                    newsRepository.save(article);
                    log.info("Saved news for {} → {}", symbol, article.getHeadline());
                }
            }
        }
    }

    private List<NewsArticle> generateMockNews(String symbol) {
        return List.of(
                NewsArticle.builder()
                        .symbol(symbol)
                        .headline(symbol + " reports strong quarterly earnings")
                        .url("https://news.example.com/" + symbol + "/earnings-" + System.currentTimeMillis())
                        .source("Financial Times")
                        .summary(symbol + " exceeded analyst expectations with record revenue.")
                        .publishedAt(LocalDateTime.now())
                        .build(),
                NewsArticle.builder()
                        .symbol(symbol)
                        .headline(symbol + " announces new product launch")
                        .url("https://news.example.com/" + symbol + "/product-" + System.currentTimeMillis())
                        .source("Reuters")
                        .summary(symbol + " unveils its latest innovation to the market.")
                        .publishedAt(LocalDateTime.now())
                        .build()
        );
    }
}