package com.stockalert.news_service.controller;

import com.stockalert.news_service.dto.NewsResponse;
import com.stockalert.news_service.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping("/{symbol}")
    public ResponseEntity<List<NewsResponse>> getNews(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(newsService.getNews(symbol, limit));
    }
}