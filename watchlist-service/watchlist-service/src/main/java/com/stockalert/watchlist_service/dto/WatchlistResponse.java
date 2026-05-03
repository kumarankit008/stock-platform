package com.stockalert.watchlist_service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class WatchlistResponse {
    private Long id;
    private String symbol;
    private LocalDateTime addedAt;
}