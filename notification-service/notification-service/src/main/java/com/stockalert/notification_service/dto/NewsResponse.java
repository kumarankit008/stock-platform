package com.stockalert.notification_service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewsResponse {
    private String id;
    private String symbol;
    private String headline;
    private String url;
    private String source;
    private String summary;
    private LocalDateTime publishedAt;
}