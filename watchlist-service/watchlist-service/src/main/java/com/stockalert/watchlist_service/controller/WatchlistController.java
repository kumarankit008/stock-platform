package com.stockalert.watchlist_service.controller;

import com.stockalert.watchlist_service.dto.*;
import com.stockalert.watchlist_service.service.WatchlistService;
import com.stockalert.watchlist_service.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistService watchlistService;
    private final JwtUtil jwtUtil;

    private Long extractUserId(String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        return (long) email.hashCode();
    }

    @GetMapping
    public ResponseEntity<List<WatchlistResponse>> getWatchlist(
            @RequestHeader("Authorization") String authHeader) {
        Long userId = extractUserId(authHeader);
        return ResponseEntity.ok(watchlistService.getWatchlist(userId));
    }

    @PostMapping
    public ResponseEntity<WatchlistResponse> addSymbol(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody WatchlistRequest req) {
        Long userId = extractUserId(authHeader);
        return ResponseEntity.ok(watchlistService.addSymbol(userId, req));
    }

    @DeleteMapping("/{symbol}")
    public ResponseEntity<Void> removeSymbol(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String symbol) {
        Long userId = extractUserId(authHeader);
        watchlistService.removeSymbol(userId, symbol);
        return ResponseEntity.noContent().build();
    }
}