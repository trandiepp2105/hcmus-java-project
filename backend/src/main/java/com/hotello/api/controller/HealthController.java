package com.hotello.api.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * Kiểm tra trạng thái server, database và redis
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final DataSource dataSource;
    private final RedisTemplate<String, Object> redisTemplate;

    public HealthController(DataSource dataSource, RedisTemplate<String, Object> redisTemplate) {
        this.dataSource = dataSource;
        this.redisTemplate = redisTemplate;
    }

    /**
     * Basic health check
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", "Hotello Backend");
        health.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(health);
    }

    /**
     * Check MySQL connection
     */
    @GetMapping("/mysql")
    public ResponseEntity<Map<String, Object>> checkMysql() {
        Map<String, Object> response = new HashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            boolean isValid = connection.isValid(2);
            response.put("status", isValid ? "UP" : "DOWN");
            response.put("database", connection.getCatalog());
            response.put("url", connection.getMetaData().getURL());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "DOWN");
            response.put("error", e.getMessage());
            return ResponseEntity.status(503).body(response);
        }
    }

    /**
     * Check Redis connection
     */
    @GetMapping("/redis")
    public ResponseEntity<Map<String, Object>> checkRedis() {
        Map<String, Object> response = new HashMap<>();
        try {
            // Test Redis connection bằng cách set và get một key
            String testKey = "health:test";
            String testValue = "OK";
            
            redisTemplate.opsForValue().set(testKey, testValue);
            Object result = redisTemplate.opsForValue().get(testKey);
            
            response.put("status", testValue.equals(result) ? "UP" : "DOWN");
            response.put("test", "SET/GET operation successful");
            
            // Xóa test key
            redisTemplate.delete(testKey);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "DOWN");
            response.put("error", e.getMessage());
            return ResponseEntity.status(503).body(response);
        }
    }

    /**
     * Check all services
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> checkAll() {
        Map<String, Object> response = new HashMap<>();
        
        // Check MySQL
        boolean mysqlUp = false;
        try (Connection connection = dataSource.getConnection()) {
            mysqlUp = connection.isValid(2);
        } catch (Exception ignored) {
        }
        
        // Check Redis
        boolean redisUp = false;
        try {
            String testKey = "health:test";
            redisTemplate.opsForValue().set(testKey, "OK");
            redisUp = redisTemplate.hasKey(testKey);
            redisTemplate.delete(testKey);
        } catch (Exception ignored) {
        }
        
        response.put("application", "UP");
        response.put("mysql", mysqlUp ? "UP" : "DOWN");
        response.put("redis", redisUp ? "UP" : "DOWN");
        response.put("overall", (mysqlUp && redisUp) ? "UP" : "DEGRADED");
        
        return ResponseEntity.ok(response);
    }
}
