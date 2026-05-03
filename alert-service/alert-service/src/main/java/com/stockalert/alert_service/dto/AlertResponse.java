package com.stockalert.alert_service.dto;

import com.stockalert.alert_service.entity.Alert.ConditionType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AlertResponse {
    private Long id;
    private String symbol;
    private ConditionType conditionType;
    private BigDecimal threshold;
    private boolean active;
    private LocalDateTime createdAt;
}