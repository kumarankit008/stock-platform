package com.stockalert.alert_service.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceEvent {
    private String symbol;
    private BigDecimal price;
    private String timestamp;
}