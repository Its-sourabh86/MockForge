package com.interviewer.common;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;

    public HealthController(DataSource dataSource, RedisConnectionFactory redisConnectionFactory) {
        this.dataSource = dataSource;
        this.redisConnectionFactory = redisConnectionFactory;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean dbOk = false;
        try (var conn = dataSource.getConnection()) {
            dbOk = conn.isValid(2);
        } catch (Exception ignored) {
        }

        boolean redisOk = false;
        try (var redisConn = redisConnectionFactory.getConnection()) {
            redisOk = "PONG".equalsIgnoreCase(redisConn.ping());
        } catch (Exception ignored) {
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", (dbOk && redisOk) ? "ok" : "degraded");
        body.put("postgres", dbOk ? "up" : "down");
        body.put("redis", redisOk ? "up" : "down");
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.status((dbOk && redisOk) ? 200 : 503).body(body);
    }
}
