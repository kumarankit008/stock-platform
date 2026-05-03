package com.stockalert.api_gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController

public class GatewayController {

    private final RestTemplate restTemplate;
    public GatewayController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private static final Map<String, String> ROUTE_MAP = new HashMap<>() {{
        put("/auth",      "http://user-service:8081");
        put("/watchlist", "http://watchlist-service:8082");
        put("/alerts",    "http://alert-service:8083");
        put("/prices",    "http://price-service:8084");
        put("/news",      "http://news-service:8085");
    }};
    private static final Logger log = LoggerFactory.getLogger(GatewayController.class);
    @RequestMapping("/**")
    public ResponseEntity<String> route(
            @RequestBody(required = false) String body,
            HttpServletRequest request) {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // find matching service
        String targetBase = ROUTE_MAP.entrySet().stream()
                .filter(e -> path.startsWith(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);

        if (targetBase == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"error\":\"Route not found\"}");
        }

        // forward headers
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.add(headerName, request.getHeader(headerName));
        }

        String targetUrl = targetBase + path;
        String queryString = request.getQueryString();
        if (queryString != null) targetUrl += "?" + queryString;

        log.info("Routing {} {} → {}", method, path, targetUrl);

        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        return restTemplate.exchange(
                targetUrl,
                HttpMethod.valueOf(method),
                entity,
                String.class
        );
    }
}