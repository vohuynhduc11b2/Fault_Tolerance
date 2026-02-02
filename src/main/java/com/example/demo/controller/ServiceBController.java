package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * SERVICE B - UNSTABLE SERVICE
 * Simulates an unstable downstream service
 * Can cause errors or delay responses to test fault tolerance
 */
@RestController
@RequestMapping("/api/b")
public class ServiceBController {

    private static final String SEPARATOR = "=".repeat(60);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Unstable API - may error or delay
     * @param fail - If true, will return error 500
     * @param delay - Delay time (milliseconds)
     * @return Response data or error
     */
    @GetMapping("/unstable")
    public ResponseEntity<Map<String, Object>> unstableEndpoint(
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0") long delay) {

        String timestamp = LocalDateTime.now().format(FORMATTER);

        System.out.println("\n" + SEPARATOR);
        System.out.println("🔥 [SERVICE B - UNSTABLE API] " + timestamp);
        System.out.println("📝 Query Parameters: { " +
                "fail: " + (fail ? "🚨 CAUSE ERROR" : "✅ Normal") +
                ", delay: " + (delay > 0 ? "⏱️ " + delay + "ms delay" : "🚀 No delay") +
                " }");
        System.out.println("🎯 Prediction: " + (fail ? "Will return HTTP 500" : "Will return success"));
        System.out.println(SEPARATOR);

        // Handle delay if present
        if (delay > 0) {
            System.out.println("⏳ Waiting " + delay + "ms before processing...");
            try {
                Thread.sleep(delay);
                System.out.println("⚡ Start processing after " + delay + "ms delay");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else {
            System.out.println("⚡ Process immediately (no delay)");
        }

        // Handle response
        return handleResponse(fail, timestamp);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        String timestamp = LocalDateTime.now().format(FORMATTER);

        System.out.println("\n" + SEPARATOR);
        System.out.println("💚 [SERVICE B - HEALTH CHECK] " + timestamp);
        System.out.println("📊 Status: Service B is running normally");
        System.out.println(SEPARATOR);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "Service B");
        response.put("timestamp", LocalDateTime.now().toString());

        System.out.println("✅ [SERVICE B] Health check response sent\n");

        return ResponseEntity.ok(response);
    }

    /**
     * Handle response based on fail parameter
     */
    private ResponseEntity<Map<String, Object>> handleResponse(boolean fail, String timestamp) {
        Map<String, Object> response = new HashMap<>();

        if (fail) {
            System.out.println("🚨 [SERVICE B] GENERATE ERROR 500 - As requested by parameter fail=true");
            System.out.println("💥 Response: HTTP 500 Internal Server Error");
            System.out.println(SEPARATOR);
            System.out.println("❌ [SERVICE B] END - Error 500\n");

            response.put("error", "Internal Server Error");
            response.put("message", "Service B is intentionally failing (fail=true parameter)");
            response.put("timestamp", LocalDateTime.now().toString());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } else {
            System.out.println("✅ [SERVICE B] PROCESSING SUCCESS - No error");
            System.out.println("🎉 Response: HTTP 200 OK with data");
            System.out.println(SEPARATOR);
            System.out.println("✅ [SERVICE B] END - Success\n");

            response.put("message", "Service B responding successfully");
            response.put("timestamp", LocalDateTime.now().toString());
            response.put("requestId", UUID.randomUUID().toString().substring(0, 9));

            return ResponseEntity.ok(response);
        }
    }
}
