package com.rate_limiter.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RateLimiterApplication {
	public static void main(String[] args) {
		SpringApplication.run(RateLimiterApplication.class, args);
	}
}

// current architecture for multi-dimension rate limiting
//RequestContext
//      ↓
//RuleEngine  → decides applicable rules
//      ↓
//KeyBuilder  → generates redis keys
//      ↓
//RateLimiterRedisClient → single LUA call
//      ↓
//DecisionAggregator → final allow / block