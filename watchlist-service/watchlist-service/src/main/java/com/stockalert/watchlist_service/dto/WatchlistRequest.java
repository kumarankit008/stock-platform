package com.stockalert.watchlist_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WatchlistRequest {

    @NotBlank
    private String symbol;
}