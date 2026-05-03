package com.stockalert.news_service.service;

import com.stockalert.news_service.dto.NewsResponse;
import com.stockalert.news_service.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;

    public List<NewsResponse> getNews(String symbol, int limit) {
        return newsRepository
                .findBySymbolOrderByPublishedAtDesc(symbol.toUpperCase(),
                        PageRequest.of(0, limit))
                .stream()
                .map(a -> new NewsResponse(
                        a.getId(), a.getSymbol(), a.getHeadline(),
                        a.getUrl(), a.getSource(), a.getSummary(),
                        a.getPublishedAt()))
                .collect(Collectors.toList());
    }
}