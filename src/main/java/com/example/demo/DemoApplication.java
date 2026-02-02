package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Application Class
 * Run with default profile → Service A (Port 8080)
 * Run with serviceb profile → Service B (Port 8081)
 * 
 * Command:
 * Service A: mvn spring-boot:run
 * Service B: mvn spring-boot:run -Dspring-boot.run.profiles=serviceb
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        
        String profile = System.getProperty("spring.profiles.active", "default");
        
        if (profile.contains("serviceb")) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("🚀 Service B (Unstable Service) running on port 8081");
            System.out.println("📊 Health check: http://localhost:8081/api/b/health");
            System.out.println("🔗 Unstable API: http://localhost:8081/api/b/unstable");
            System.out.println("💡 Query parameters:");
            System.out.println("   - fail=true  : Return error 500");
            System.out.println("   - delay=ms   : Delay response (milliseconds)");
            System.out.println("   - fail=true&delay=3000 : Error with delay");
            System.out.println("=".repeat(60) + "\n");
        } else {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("🚀 Service A (Gateway) running on port 8080");
            System.out.println("📊 Health check: http://localhost:8080/health");
            System.out.println("🔗 Available endpoints:");
            System.out.println("   GET /retry?fail=true&delay=1000  - Retry pattern");
            System.out.println("   GET /cb?fail=true                - Circuit Breaker");
            System.out.println("   GET /rate-limit                  - Rate Limiter");
            System.out.println("   GET /bulkhead                    - Bulkhead pattern");
            System.out.println("   GET /cb-status                   - Circuit Breaker status");
            System.out.println("🎯 Target Service B: http://localhost:8081");
            System.out.println("=".repeat(60) + "\n");
        }
    }

}
