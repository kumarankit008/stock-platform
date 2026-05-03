package com.stockalert.price_service.service;

import com.stockalert.price_service.dto.PriceResponse;
import com.stockalert.price_service.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceService {

    private final StringRedisTemplate redisTemplate;
    private final PriceHistoryRepository priceHistoryRepository;

    public PriceResponse getPrice(String symbol) {
        // Step 1 — check Redis first
        String cached = redisTemplate.opsForValue().get("price:" + symbol.toUpperCase());

        if (cached != null) {
            log.info("Cache HIT for {}", symbol);
            return new PriceResponse(
                    symbol.toUpperCase(),
                    new BigDecimal(cached),
                    "cache",
                    LocalDateTime.now()
            );
        }

        // Step 2 — Redis miss, fall back to DB
        log.info("Cache MISS for {} — falling back to DB", symbol);
        return priceHistoryRepository
                .findTopBySymbolOrderByFetchedAtDesc(symbol.toUpperCase())
                .map(p -> new PriceResponse(
                        p.getSymbol(),
                        p.getPrice(),
                        "db",
                        p.getFetchedAt()
                ))
                .orElseThrow(() -> new RuntimeException("No price found for " + symbol));
    }
}