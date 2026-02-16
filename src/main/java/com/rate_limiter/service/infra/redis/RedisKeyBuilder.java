package com.rate_limiter.service.infra.redis;

import com.rate_limiter.service.model.RequestContext;
import com.rate_limiter.service.rule.RateLimitRule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RedisKeyBuilder {
    public List<String> buildKeys(
            RequestContext ctx,
            List<RateLimitRule> rules
    ){
        List<String> keys = new ArrayList<>();

        for(RateLimitRule rule : rules){
            switch (rule.dimension()){
                case "user":
                    keys.add("rate:user:"+ctx.getUserId());

                case "ip":
                    keys.add("rate:user:"+ctx.getIp());

                case "user_api":
                    keys.add("rate:user:"+ctx.getUserId()+":api:"+ctx.getEndpoint());
            }
        }
        return keys;
    }
}

// keys that will be stored in redis
// [rate:user:1, rate:user:1.0.0.0, rater:user:1:health]