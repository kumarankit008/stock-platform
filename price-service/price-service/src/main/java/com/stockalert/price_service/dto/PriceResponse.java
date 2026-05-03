package com.stockalert.price_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class PriceResponse {
    private String symbol;
    private BigDecimal price;
    private String source;
    private LocalDateTime fetchedAt;
}