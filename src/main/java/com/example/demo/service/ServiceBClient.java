package com.example.demo.service;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to call Service B with Fault Tolerance patterns
 */
@Service
public class ServiceBClient {

    private final RestTemplate restTemplate;

    @Value("${service-b.url:http://localhost:8081}")
    private String serviceBUrl;

    private int retryCount = 0;

    public ServiceBClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 1️⃣ RETRY PATTERN
     * Automatically retry on error
     */
    @Retry(name = "serviceB", fallbackMethod = "retryFallback")
    public Map<String, Object> callServiceBWithRetry(boolean fail, long delay) {
        retryCount++;
        System.out.println("🔄 [RETRY] Attempt " + retryCount + "...");
        System.out.println("🔄 [RETRY] Calling Service B...");

        String url = String.format("%s/api/b/unstable?fail=%s&delay=%d",
                serviceBUrl, fail, delay);

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        retryCount = 0; // Reset counter on success
        return response;
    }

    /**
     * Fallback method cho Retry
     */
    @SuppressWarnings("unused")
    private Map<String, Object> retryFallback(boolean fail, long delay, Exception e) {
        System.out.println("🔄 [RETRY] Max attempts reached → Fallback");
        retryCount = 0;

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("success", false);
        fallback.put("message", "Service B unavailable after retries");
        fallback.put("fallback", "Using cached/default response");
        fallback.put("error", e.getMessage());
        fallback.put("pattern", "Retry");
        fallback.put("timestamp", LocalDateTime.now().toString());

        return fallback;
    }

    /**
     * 2️⃣ CIRCUIT BREAKER PATTERN
     * Prevent calling Service B when errors persist
     */
    @CircuitBreaker(name = "serviceB", fallbackMethod = "circuitBreakerFallback")
    public Map<String, Object> callServiceBWithCircuitBreaker(boolean fail, long delay) {
        System.out.println("⚡ [CIRCUIT BREAKER] Calling Service B...");

        String url = String.format("%s/api/b/unstable?fail=%s&delay=%d",
                serviceBUrl, fail, delay);

        return restTemplate.getForObject(url, Map.class);
    }

    /**
     * Fallback method cho Circuit Breaker
     */
    @SuppressWarnings("unused")
    private Map<String, Object> circuitBreakerFallback(boolean fail, long delay, Exception e) {
        System.out.println("⚡ [CIRCUIT] State: 🔴 OPEN → Returning fallback");

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("success", false);
        fallback.put("message", "Service B is currently unavailable (Circuit Breaker OPEN)");
        fallback.put("fallback", "Using cached response");
        fallback.put("error", e.getMessage());
        fallback.put("pattern", "Circuit Breaker");
        fallback.put("timestamp", LocalDateTime.now().toString());

        return fallback;
    }

    /**
     * 3️⃣ RATE LIMITER PATTERN
     * Limit number of requests in a time period
     */
    @RateLimiter(name = "serviceB", fallbackMethod = "rateLimiterFallback")
    public Map<String, Object> callServiceBWithRateLimit(boolean fail, long delay) {
        System.out.println("🚦 [RATE LIMITER] Request allowed");

        String url = String.format("%s/api/b/unstable?fail=%s&delay=%d",
                serviceBUrl, fail, delay);

        return restTemplate.getForObject(url, Map.class);
    }

    /**
     * Fallback method cho Rate Limiter
     */
    @SuppressWarnings("unused")
    private Map<String, Object> rateLimiterFallback(boolean fail, long delay, Exception e) {
        System.out.println("🚦 [RATE LIMITER] ❌ Limit exceeded → Fallback");

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("success", false);
        fallback.put("error", "Too many requests");
        fallback.put("message", "Rate limit exceeded. Please try again later.");
        fallback.put("limit", "2 requests per 10 seconds");
        fallback.put("pattern", "Rate Limiter");
        fallback.put("timestamp", LocalDateTime.now().toString());

        return fallback;
    }

    /**
     * 4️⃣ BULKHEAD PATTERN
     * Limit number of concurrent requests
     */
    @Bulkhead(name = "serviceB", fallbackMethod = "bulkheadFallback")
    public Map<String, Object> callServiceBWithBulkhead(boolean fail, long delay) {
        System.out.println("🛡️ [BULKHEAD] ✅ START - Processing request...");

        String url = String.format("%s/api/b/unstable?fail=%s&delay=%d",
                serviceBUrl, fail, delay);

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        // Giữ request lâu để tạo concurrency (giống JS version)
        try {
            System.out.println("🛡️ [BULKHEAD] ⏳ Processing for 4 seconds...");
            Thread.sleep(4000);
            System.out.println("🛡️ [BULKHEAD] 🎉 END");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return response;
    }

    /**
     * Fallback method cho Bulkhead
     */
    @SuppressWarnings("unused")
    private Map<String, Object> bulkheadFallback(boolean fail, long delay, Exception e) {
        System.out.println("🛡️ [BULKHEAD] ❌ REJECT - limit exceeded");

        Map<String, Object> fallback = new HashMap<>();
        fallback.put("success", false);
        fallback.put("error", "Bulkhead limit exceeded");
        fallback.put("message", "Too many concurrent requests (max 2)");
        fallback.put("pattern", "Bulkhead");
        fallback.put("timestamp", LocalDateTime.now().toString());

        return fallback;
    }
}
