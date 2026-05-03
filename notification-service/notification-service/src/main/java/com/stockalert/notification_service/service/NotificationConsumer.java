package com.stockalert.notification_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockalert.notification_service.dto.AlertTriggeredEvent;
import com.stockalert.notification_service.dto.NewsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final ObjectMapper objectMapper;

    @Value("${news.service.url}")
    private String newsServiceUrl;

    @KafkaListener(topics = "alert-triggered", groupId = "notification-group")
    public void onAlertTriggered(String message) {
        try {
            AlertTriggeredEvent event = objectMapper.readValue(message, AlertTriggeredEvent.class);
            log.info("Alert received: User {} — {} {} {}",
                    event.getUserId(), event.getSymbol(),
                    event.getConditionType(), event.getActualPrice());

            List<NewsResponse> news = fetchNews(event.getSymbol());
            sendNotification(event, news);

        } catch (Exception e) {
            log.error("Failed to process alert-triggered: {}", e.getMessage());
        }
    }

    private List<NewsResponse> fetchNews(String symbol) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = newsServiceUrl + "/news/" + symbol + "?limit=3";
            NewsResponse[] news = restTemplate.getForObject(url, NewsResponse[].class);
            return news != null ? Arrays.asList(news) : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Could not fetch news for {}: {}", symbol, e.getMessage());
            return Collections.emptyList();
        }
    }

    private void sendNotification(AlertTriggeredEvent event, List<NewsResponse> news) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== ALERT NOTIFICATION ==========\n");
        sb.append(String.format("User ID  : %s%n", event.getUserId()));
        sb.append(String.format("Symbol   : %s%n", event.getSymbol()));
        sb.append(String.format("Condition: %s %s%n", event.getConditionType(), event.getThreshold()));
        sb.append(String.format("Price    : %s%n", event.getActualPrice()));
        sb.append(String.format("Time     : %s%n", event.getTimestamp()));
        sb.append("----------------------------------------\n");
        sb.append("Related News:\n");
        if (news.isEmpty()) {
            sb.append("  No news available\n");
        } else {
            news.forEach(n -> sb.append(String.format("  • %s (%s)%n", n.getHeadline(), n.getSource())));
        }
        sb.append("========================================\n");
        log.info(sb.toString());
    }
}