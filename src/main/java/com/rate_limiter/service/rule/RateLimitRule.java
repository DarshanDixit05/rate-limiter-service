package com.rate_limiter.service.rule;

public record RateLimitRule(String dimension, int capacity, double refillRate) {}
