package com.interviewer.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisConfig {

    private static final Logger log = LoggerFactory.getLogger(RedisConfig.class);

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void verifyRedisConnection(ApplicationReadyEvent event) {
        RedisConnectionFactory factory = event.getApplicationContext().getBean(RedisConnectionFactory.class);
        try (var conn = factory.getConnection()) {
            String pong = conn.ping();
            log.info("Redis connected successfully (PING -> {})", pong);
        } catch (Exception ex) {
            log.error("Redis connection failed on startup: {}", ex.getMessage());
        }
    }
}
