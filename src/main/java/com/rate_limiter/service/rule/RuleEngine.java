package com.rate_limiter.service.rule;

import com.rate_limiter.service.model.RequestContext;

import java.util.ArrayList;
import java.util.List;

// place where rules of the rate limiter are configured
public class RuleEngine {

    public List<RateLimitRule> evaluate(RequestContext requestContext){
        List<RateLimitRule> rules = new ArrayList<>();

        rules.add(new RateLimitRule("user", 10, 1));
        rules.add(new RateLimitRule("ip", 20, 2));
        rules.add(new RateLimitRule("user_api", 5, 1));

        return rules;
    }
}
