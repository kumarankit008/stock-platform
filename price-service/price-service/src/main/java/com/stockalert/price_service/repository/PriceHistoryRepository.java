package com.stockalert.price_service.repository;

import com.stockalert.price_service.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    Optional<PriceHistory> findTopBySymbolOrderByFetchedAtDesc(String symbol);
}