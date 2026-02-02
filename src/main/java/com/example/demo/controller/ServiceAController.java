package com.example.demo.controller;

import com.example.demo.service.ServiceBClient;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * SERVICE A - CLIENT / GATEWAY
 * Apply Fault Tolerance techniques when calling Service B
 */
@RestController
@RequestMapping
public class ServiceAController {

    private static final String SEPARATOR = "=".repeat(60);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ServiceBClient serviceBClient;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public ServiceAController(ServiceBClient serviceBClient,
                              CircuitBreakerRegistry circuitBreakerRegistry) {
        this.serviceBClient = serviceBClient;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    /**
     * 1️⃣ RETRY PATTERN
     * When Service B fails, automatically retry with exponential backoff
     */
    @GetMapping("/retry")
    public ResponseEntity<Map<String, Object>> retryPattern(
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0") long delay) {

        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.println("\n" + SEPARATOR);
        System.out.println("🔄 [RETRY PATTERN] " + timestamp);
        System.out.println("📝 Request params: { fail=" + fail + ", delay=" + delay + " }");
        System.out.println(SEPARATOR);

        try {
            Map<String, Object> result = serviceBClient.callServiceBWithRetry(fail, delay);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Request successful after retries");
            response.put("data", result);
            response.put("pattern", "Retry");

            System.out.println(SEPARATOR);
            System.out.println("✅ [RETRY PATTERN] END - Success\n");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(SEPARATOR);
            System.out.println("❌ [RETRY PATTERN] END - Error\n");
            throw e;
        }
    }

    /**
     * 2️⃣ CIRCUIT BREAKER PATTERN
     * Prevent calling Service B when errors persist
     */
    @GetMapping("/cb")
    public ResponseEntity<Map<String, Object>> circuitBreakerPattern(
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0") long delay) {

        String timestamp = LocalDateTime.now().format(FORMATTER);
        var circuitBreaker = circuitBreakerRegistry.circuitBreaker("serviceB");
        String state = circuitBreaker.getState().toString();

        String stateEmoji = switch (state) {
            case "CLOSED" -> "🔵";
            case "OPEN" -> "🔴";
            case "HALF_OPEN" -> "🟡";
            default -> "❓";
        };

        System.out.println("\n" + SEPARATOR);
        System.out.println("⚡ [CIRCUIT BREAKER] " + timestamp);
        System.out.println("📝 Request params: { fail=" + fail + ", delay=" + delay + " }");
        System.out.println("🔍 Circuit state: " + stateEmoji + " " + state);
        System.out.println(SEPARATOR);

        try {
            Map<String, Object> result = serviceBClient.callServiceBWithCircuitBreaker(fail, delay);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            response.put("circuitState", state);
            response.put("pattern", "Circuit Breaker");

            System.out.println(SEPARATOR);
            System.out.println("✅ [CIRCUIT BREAKER] END - Success\n");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("circuitState", circuitBreaker.getState().toString());
            response.put("pattern", "Circuit Breaker");

            System.out.println(SEPARATOR);
            System.out.println("❌ [CIRCUIT BREAKER] END - Error\n");

            return ResponseEntity.ok(response);
        }
    }

    /**
     * 3️⃣ RATE LIMITER PATTERN
     * Limit number of requests over time
     */
    @GetMapping("/rate-limit")
    public ResponseEntity<Map<String, Object>> rateLimiterPattern(
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0") long delay) {

        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.println("\n" + SEPARATOR);
        System.out.println("🚦 [RATE LIMITER] " + timestamp);
        System.out.println("📝 Request params: { fail=" + fail + ", delay=" + delay + " }");
        System.out.println(SEPARATOR);

        try {
            Map<String, Object> result = serviceBClient.callServiceBWithRateLimit(fail, delay);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            response.put("message", "Request processed successfully");
            response.put("pattern", "Rate Limiter");

            System.out.println(SEPARATOR);
            System.out.println("✅ [RATE LIMITER] END - Success\n");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(SEPARATOR);
            System.out.println("❌ [RATE LIMITER] END - Error\n");

            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("pattern", "Rate Limiter");

            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 4️⃣ BULKHEAD PATTERN
     * Limit number of concurrent requests
     */
    @GetMapping("/bulkhead")
    public ResponseEntity<Map<String, Object>> bulkheadPattern(
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0") long delay) {

        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.println("\n" + SEPARATOR);
        System.out.println("🛡️ [BULKHEAD] " + timestamp);
        System.out.println(SEPARATOR);

        try {
            Map<String, Object> result = serviceBClient.callServiceBWithBulkhead(fail, delay);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            response.put("pattern", "Bulkhead");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("pattern", "Bulkhead");

            return ResponseEntity.status(503).body(response);
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "Service A");
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("patterns", new String[]{"Retry", "Circuit Breaker", "Rate Limiter", "Bulkhead"});

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint to view Circuit Breaker status
     */
    @GetMapping("/cb-status")
    public ResponseEntity<Map<String, Object>> circuitBreakerStatus() {
        var circuitBreaker = circuitBreakerRegistry.circuitBreaker("serviceB");
        var metrics = circuitBreaker.getMetrics();

        Map<String, Object> stats = new HashMap<>();
        stats.put("state", circuitBreaker.getState().toString());
        stats.put("failureRate", metrics.getFailureRate());
        stats.put("numberOfBufferedCalls", metrics.getNumberOfBufferedCalls());
        stats.put("numberOfFailedCalls", metrics.getNumberOfFailedCalls());
        stats.put("numberOfSuccessfulCalls", metrics.getNumberOfSuccessfulCalls());

        Map<String, Object> response = new HashMap<>();
        response.put("circuitState", circuitBreaker.getState().toString());
        response.put("stats", stats);

        return ResponseEntity.ok(response);
    }
}
