package com.rate_limiter.service.infra.redis;

import com.rate_limiter.service.model.RateLimitDecisionResponse;
import com.rate_limiter.service.rule.RateLimitRule;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RateLimiterRedisClient {
    private final long MAX_REQUEST_PER_USER = 1;
    private final double BUCKET_TOKEN_REFILL_RATE_PER_SECOND = 10.0/60.0;

    private final RedisTemplate<String, String> redisTemplate;
    private final DefaultRedisScript<List> rateLimiterScript;

    public RateLimiterRedisClient(RedisTemplate<String, String> redisTemplate,
        DefaultRedisScript<List> rateLimiterScript
    ) {
        this.redisTemplate = redisTemplate;
        this.rateLimiterScript = rateLimiterScript;
    }

    @SuppressWarnings("unchecked")
    public RateLimitDecisionResponse check(List<String> keys, List<RateLimitRule> rules){
        List<String>args = new ArrayList<>();
        args.add(String.valueOf(System.currentTimeMillis()));
        for(RateLimitRule rule : rules){
            args.add(String.valueOf(rule.capacity()));
            args.add(String.valueOf(rule.refillRate()));
        }
        List<Object> result =(List<Object>)redisTemplate.execute(
                rateLimiterScript,
                keys,
                args.toArray()
        );

        if(result == null || result.size()<3){
            throw new IllegalStateException("Invalid redis response");
        }

        boolean allowed = ((Long) result.get(0)) == 1;
        long tokensLeft = (Long) result.get(1);
        long retryAfter = (Long) result.get(2);

        return new RateLimitDecisionResponse(tokensLeft, retryAfter, allowed);
    }
}
