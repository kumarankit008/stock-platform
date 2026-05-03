package com.stockalert.notification_service.dto;

import lombok.*;
import java.math.BigDecimal;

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