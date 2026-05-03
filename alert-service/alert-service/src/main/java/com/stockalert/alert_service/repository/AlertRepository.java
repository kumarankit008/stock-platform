package com.stockalert.alert_service.repository;

import com.stockalert.alert_service.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByUserId(Long userId);
    List<Alert> findBySymbolAndActiveTrue(String symbol);
    boolean existsByIdAndUserId(Long id, Long userId);
}