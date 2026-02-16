package com.rate_limiter.service.service;

import com.rate_limiter.service.infra.redis.RedisKeyBuilder;
import com.rate_limiter.service.model.RateLimitDecisionResponse;
import com.rate_limiter.service.infra.redis.RateLimiterRedisClient;
import com.rate_limiter.service.model.RequestContext;
import com.rate_limiter.service.rule.RateLimitRule;
import com.rate_limiter.service.rule.RuleEngine;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RateLimiterService {

    @Autowired
    private final MeterRegistry meterRegistry;

    private final Counter totalRequests;
    private final Counter allowedRequests;
    private final Counter blockedRequests;
    private final Counter redisFailures;

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    private final RateLimiterRedisClient rateLimiterRedisClient;
    private final RuleEngine ruleEngine;
    private final RedisKeyBuilder redisKeyBuilder;


    public RateLimiterService(MeterRegistry meterRegistry, RateLimiterRedisClient rateLimiterRedisClient, RuleEngine ruleEngine, RedisKeyBuilder redisKeyBuilder){
        this.rateLimiterRedisClient = rateLimiterRedisClient;
        this.ruleEngine = ruleEngine;
        this.redisKeyBuilder = redisKeyBuilder;




        // metrics
        this.meterRegistry = meterRegistry;

        this.totalRequests = meterRegistry.counter("rate_limiter.requests.total");
        this.allowedRequests = meterRegistry.counter("rate_limiter.requests.allowed");
        this.blockedRequests  = meterRegistry.counter("rate_limiter.requests.blocked");
        this.redisFailures = meterRegistry.counter("rate_limiter.redis.failures");
    }

    // If redis fails we allow all the requests as of now
    public RateLimitDecisionResponse isAllowed(RequestContext requestContext){
        // format the key with user id
        String key = this.userKey(requestContext.getUserId());
        Timer.Sample sample = Timer.start(meterRegistry);
        try{
            totalRequests.increment();
//            RateLimitDecisionResponse decisionResponse = rateLimiterRedisClient.check(key, System.currentTimeMillis());
//            if(!decisionResponse.allowed()){
//                blockedRequests.increment();
//                log.warn(
//                        "rate_limit_decision key={} retryAfter={} rule={}",
//                        key,
//                        decisionResponse.retryAfterTimeStamp,
//                        "USER"
//                );
//            }else{
//                allowedRequests.increment();
//                log.info(
//                        "rate_limit_decision key={} allowed={} tokensLeft={} retryAfter={} rule={}",
//                        key,
//                        decisionResponse.allowed(),
//                        decisionResponse.tokensLeft,
//                        decisionResponse.retryAfterTimeStamp,
//                        "USER"
//                );
//            }
            List<RateLimitRule> rules = ruleEngine.evaluate(requestContext);
            List<String> keys = redisKeyBuilder.buildKeys(requestContext, rules);

            return rateLimiterRedisClient.check(keys, rules);
        }catch (Exception e){
            redisFailures.increment();
            System.out.println("An exception occurred while checking redis store : "+e.getMessage());
            log.debug(
                    "rate_limit_decision key={} allowed={} tokensLeft={} retryAfter={} rule={}",
                    key,
                    true,
                    Long.MAX_VALUE,
                    0,
                    "USER"
            );
            return new RateLimitDecisionResponse(
                    Long.MAX_VALUE,
                    0,
                    true
            );
        }finally {
            sample.stop(meterRegistry.timer("rate_limiter.decision.latency"));
        }
    }

    private String userKey(String userId) {
        return "rate:user:" + userId;
    }
}
