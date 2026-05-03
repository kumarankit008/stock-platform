package com.stockalert.alert_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockalert.alert_service.dto.AlertTriggeredEvent;
import com.stockalert.alert_service.dto.PriceEvent;
import com.stockalert.alert_service.entity.Alert;
import com.stockalert.alert_service.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertConsumer {

    private final AlertRepository alertRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "price-updated", groupId = "alert-group")
    public void onPriceUpdated(String message) {
        try {
            PriceEvent event = objectMapper.readValue(message, PriceEvent.class);
            log.info("Received price event: {} → {}", event.getSymbol(), event.getPrice());

            List<Alert> alerts = alertRepository
                    .findBySymbolAndActiveTrue(event.getSymbol());

            for (Alert alert : alerts) {
                log.info("Checking alert {} — {} {} {} vs current {}",
                        alert.getId(), alert.getSymbol(),
                        alert.getConditionType(), alert.getThreshold(),
                        event.getPrice());
                if (isConditionMet(alert, event.getPrice())) {
                    log.info("Alert triggered! User {} → {} {} {}",
                            alert.getUserId(), alert.getSymbol(),
                            alert.getConditionType(), alert.getThreshold());

                    // mark alert as inactive so it doesn't fire again
                    alert.setActive(false);
                    alert.setTriggeredAt(LocalDateTime.now());
                    alert.setTriggeredPrice(event.getPrice());
                    alertRepository.save(alert);

                    // publish alert-triggered event
                    publishAlertTriggered(alert, event.getPrice());
                }
            }

        } catch (Exception e) {
            log.error("Failed to process price event: {}", e.getMessage());
        }
    }

    private boolean isConditionMet(Alert alert, BigDecimal currentPrice) {
        return switch (alert.getConditionType()) {
            case ABOVE -> currentPrice.compareTo(alert.getThreshold()) > 0;
            case BELOW -> currentPrice.compareTo(alert.getThreshold()) < 0;
        };
    }

    private void publishAlertTriggered(Alert alert, BigDecimal actualPrice) {
        try {
            AlertTriggeredEvent event = new AlertTriggeredEvent(
                    alert.getUserId(),
                    alert.getSymbol(),
                    alert.getConditionType().name(),
                    alert.getThreshold(),
                    actualPrice,
                    Instant.now().toString()
            );
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("alert-triggered", alert.getUserId().toString(), json);
            log.info("Published alert-triggered → {}", json);
        } catch (Exception e) {
            log.error("Failed to publish alert-triggered: {}", e.getMessage());
        }
    }
}