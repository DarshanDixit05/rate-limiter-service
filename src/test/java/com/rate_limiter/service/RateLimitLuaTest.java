package com.rate_limiter.service;

import com.redis.testcontainers.RedisContainer;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


import java.util.List;

@SpringBootTest
@Testcontainers
public class RateLimitLuaTest {
    static RedisContainer redis = new RedisContainer("redis:7-alpine");

    @Container
    StringRedisTemplate redisTemplate;

    @DynamicPropertySource
    static void redisProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @Autowired
    DefaultRedisScript<List<Long>> rateLimiterScript;

    @Test
    public void first_request_should_be_allowed() {
        String key = "rate:user:1";
        long now = System.currentTimeMillis();

        List<Long> result = redisTemplate.execute(
                rateLimiterScript,
                List.of(key),
                String.valueOf(now),
                "5",   // max tokens
                "1"    // refill/sec
        );

        assertEquals(1L, result.get(0)); // allowed
        assertEquals(4L, result.get(1)); // tokens left
    }

    @Test
    public void exceeding_limit_should_block() {
        String key = "rate:user:2";
        long now = System.currentTimeMillis();

        for (int i = 0; i < 5; i++) {
            redisTemplate.execute(rateLimiterScript, List.of(key),
                    String.valueOf(now), "5", "0");
        }

        List<Long> blocked = redisTemplate.execute(
                rateLimiterScript,
                List.of(key),
                String.valueOf(now),
                "5", "0"
        );

        assertEquals(0L, blocked.get(0)); // blocked
        assertTrue(blocked.get(2) > 0);   // retryAfter
    }


}