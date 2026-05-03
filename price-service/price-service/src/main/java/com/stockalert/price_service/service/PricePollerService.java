package com.stockalert.price_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockalert.price_service.dto.PriceEvent;
import com.stockalert.price_service.entity.PriceHistory;
import com.stockalert.price_service.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricePollerService {

    private final StringRedisTemplate redisTemplate;
    private final PriceHistoryRepository priceHistoryRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${price.poll.symbols}")
    private String symbolsConfig;

    private final Random random = new Random();

    private final Map<String, BigDecimal> basePrices = new HashMap<>() {{
        put("AAPL", new BigDecimal("182.50"));
        put("GOOGL", new BigDecimal("175.20"));
        put("INFY", new BigDecimal("149.30"));
        put("MSFT", new BigDecimal("415.80"));
    }};

    @Scheduled(fixedRateString = "${price.poll.interval}")
    public void pollPrices() {
        String[] symbols = symbolsConfig.split(",");
        for (String symbol : symbols) {
            BigDecimal price = simulatePrice(symbol);
            storeInRedis(symbol, price);
            storeInDb(symbol, price);
            publishToKafka(symbol, price);
            log.info("Polled {} → {}", symbol, price);
        }
    }

    private BigDecimal simulatePrice(String symbol) {
        BigDecimal base = basePrices.getOrDefault(symbol, new BigDecimal("100.00"));
        double change = 1 + (random.nextDouble() * 0.02 - 0.01);
        return base.multiply(new BigDecimal(change))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void storeInRedis(String symbol, BigDecimal price) {
        redisTemplate.opsForValue().set(
                "price:" + symbol,
                price.toString(),
                Duration.ofSeconds(90)
        );
    }

    private void storeInDb(String symbol, BigDecimal price) {
        priceHistoryRepository.save(
                PriceHistory.builder()
                        .symbol(symbol)
                        .price(price)
                        .build()
        );
    }

    private void publishToKafka(String symbol, BigDecimal price) {
        try {
            PriceEvent event = new PriceEvent(symbol, price, Instant.now().toString());
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("price-updated", symbol, json);
            log.info("Published to Kafka → {}", json);
        } catch (Exception e) {
            log.error("Failed to publish to Kafka", e);
        }
    }
}