package com.stockalert.news_service.repository;

import com.stockalert.news_service.entity.NewsArticle;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface NewsRepository extends MongoRepository<NewsArticle, String> {
    List<NewsArticle> findBySymbolOrderByPublishedAtDesc(String symbol, Pageable pageable);
    Optional<NewsArticle> findByUrl(String url);
}