package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.config.GlobalExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ConcurrentHashMap<String, AtomicLong> pageViews = new ConcurrentHashMap<>();

    @PostMapping("/track")
    public ResponseEntity<?> trackEvent(@RequestBody(required = false) Map<String, String> payload) {
        String event = (payload != null && payload.get("event") != null) ? payload.get("event") : "pageview";
        pageViews.computeIfAbsent(event, k -> new AtomicLong(0)).incrementAndGet();
        return ResponseEntity.ok(Map.of("tracked", true));
    }

    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        return ResponseEntity.ok(Map.of(
                "events", pageViews,
                "recentErrorsCount", GlobalExceptionHandler.getRecentErrors().size()
        ));
    }
}
