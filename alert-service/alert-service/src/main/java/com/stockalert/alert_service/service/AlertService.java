package com.stockalert.alert_service.service;

import com.stockalert.alert_service.dto.*;
import com.stockalert.alert_service.entity.Alert;
import com.stockalert.alert_service.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;

    public List<AlertResponse> getAlerts(Long userId) {
        return alertRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AlertResponse createAlert(Long userId, AlertRequest req) {
        Alert alert = Alert.builder()
                .userId(userId)
                .symbol(req.getSymbol().toUpperCase())
                .conditionType(req.getConditionType())
                .threshold(req.getThreshold())
                .active(true)
                .build();

        alertRepository.save(alert);
        return toResponse(alert);
    }

    public void deleteAlert(Long userId, Long alertId) {
        if (!alertRepository.existsByIdAndUserId(alertId, userId))
            throw new RuntimeException("Alert not found");

        alertRepository.deleteById(alertId);
    }

    private AlertResponse toResponse(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getSymbol(),
                alert.getConditionType(),
                alert.getThreshold(),
                alert.isActive(),
                alert.getCreatedAt()
        );
    }
}