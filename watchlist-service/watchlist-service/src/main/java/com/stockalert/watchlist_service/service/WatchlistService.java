package com.stockalert.watchlist_service.service;

import com.stockalert.watchlist_service.dto.*;
import com.stockalert.watchlist_service.entity.Watchlist;
import com.stockalert.watchlist_service.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;

    public List<WatchlistResponse> getWatchlist(Long userId) {
        return watchlistRepository.findByUserId(userId)
                .stream()
                .map(w -> new WatchlistResponse(w.getId(), w.getSymbol(), w.getAddedAt()))
                .collect(Collectors.toList());
    }

    public WatchlistResponse addSymbol(Long userId, WatchlistRequest req) {
        if (watchlistRepository.existsByUserIdAndSymbol(userId, req.getSymbol().toUpperCase()))
            throw new RuntimeException("Symbol already in watchlist");

        Watchlist watchlist = Watchlist.builder()
                .userId(userId)
                .symbol(req.getSymbol().toUpperCase())
                .build();

        watchlistRepository.save(watchlist);
        return new WatchlistResponse(watchlist.getId(), watchlist.getSymbol(), watchlist.getAddedAt());
    }

    @Transactional
    public void removeSymbol(Long userId, String symbol) {
        if (!watchlistRepository.existsByUserIdAndSymbol(userId, symbol.toUpperCase()))
            throw new RuntimeException("Symbol not found in watchlist");

        watchlistRepository.deleteByUserIdAndSymbol(userId, symbol.toUpperCase());
    }
}