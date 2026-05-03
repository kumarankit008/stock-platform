package com.stockalert.alert_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AlertTriggeredEvent {
    private Long userId;
    private String symbol;
    private String conditionType;
    private BigDecimal threshold;
    private BigDecimal actualPrice;
    private String timestamp;
}