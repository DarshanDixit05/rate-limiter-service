package com.rate_limiter.service.infra.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

@Configuration
public class RateLimiterLuaConfig {
    // Go through all the keys and rules. For each key eg : rate:user:1 , rules are like [capUserId, refillUserId]
    // 1. Check for the key inside redis cache, if not found insert allowed capacity of tokens from the rule.
    // 2. Then check the count of token from the lastUpdated time to current time with the rules given.
    // 3. If tokens are available (>1) then update the last updated time and token available for the key in redis, reduce the token by 1 and pass the request
    // 4. If either one of the dimension in the keys fail to pass then time out the request by returning false and retry after using the rules provided.

    // check code for logic
    private static final String LUA_SCRIPT = """
            local now = tonumber(ARGV[1])
            
            local argIndex = 2
            
            for i = 1, #KEYS do
                local key = KEYS[i]
            
                local capacity = tonumber(ARGV[argIndex])
                local refillRate = tonumber(ARGV[argIndex + 1])
                argIndex = argIndex + 2
            
                local data = redis.call("HMGET", key, "tokens", "lastRefillTimestamp")
                local tokens = tonumber(data[1])
                local lastRefill = tonumber(data[2])
            
                if tokens == nil then
                    tokens = capacity
                    lastRefill = now
                end
            
                local elapsed = (now - lastRefill) / 1000
                local refill = elapsed * refillRate
                tokens = math.min(capacity, tokens + refill)
            
                if tokens < 1 then
                    local missing = 1 - tokens
                    local retryAfter = math.ceil(missing / refillRate)
                    return {0, retryAfter}
                end
            
                tokens = tokens - 1
            
                redis.call("HSET", key,
                    "tokens", tokens,
                    "lastRefillTimestamp", now
                )
            end
            
            return {1, 0}
            """;

    @Bean
    public DefaultRedisScript<List> rateLimiterScript() {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setScriptText(LUA_SCRIPT);
        script.setResultType(List.class);
        return script;
    }
}
