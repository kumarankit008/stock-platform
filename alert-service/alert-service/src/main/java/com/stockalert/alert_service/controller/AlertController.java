package com.stockalert.alert_service.controller;

import com.stockalert.alert_service.dto.*;
import com.stockalert.alert_service.service.AlertService;
import com.stockalert.alert_service.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;
    private final JwtUtil jwtUtil;

    private Long extractUserId(String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        return (long) email.hashCode();
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAlerts(
            @RequestHeader("Authorization") String authHeader) {
        Long userId = extractUserId(authHeader);
        return ResponseEntity.ok(alertService.getAlerts(userId));
    }

    @PostMapping
    public ResponseEntity<AlertResponse> createAlert(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody AlertRequest req) {
        Long userId = extractUserId(authHeader);
        return ResponseEntity.ok(alertService.createAlert(userId, req));
    }

    @DeleteMapping("/{alertId}")
    public ResponseEntity<Void> deleteAlert(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long alertId) {
        Long userId = extractUserId(authHeader);
        alertService.deleteAlert(userId, alertId);
        return ResponseEntity.noContent().build();
    }
}