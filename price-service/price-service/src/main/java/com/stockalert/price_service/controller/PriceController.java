package com.stockalert.price_service.controller;

import com.stockalert.price_service.dto.PriceResponse;
import com.stockalert.price_service.service.PriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @GetMapping("/{symbol}")
    public ResponseEntity<PriceResponse> getPrice(@PathVariable String symbol) {
        return ResponseEntity.ok(priceService.getPrice(symbol));
    }
}