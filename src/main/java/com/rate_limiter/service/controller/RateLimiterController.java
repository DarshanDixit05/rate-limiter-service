package com.rate_limiter.service.controller;

import com.rate_limiter.service.model.RateLimitDecisionResponse;
import com.rate_limiter.service.model.RequestContext;
import com.rate_limiter.service.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.HashMap;
import java.util.Map;

@Controller
public class RateLimiterController {
    @Autowired
    RateLimiterService rateLimiterService;

    @GetMapping("/api/test")
    public ResponseEntity<String> TestRateLimit(@RequestHeader("X-User-Id") String userId, HttpServletRequest request){

        if(userId==null || userId.isBlank()){
            return ResponseEntity.badRequest().body("Missing X-User-Id header");
        }

        RequestContext requestContext = new RequestContext(
                userId,
                request.getRemoteAddr(),
                request.getRequestURI(),
                "web"
        );

        RateLimitDecisionResponse decisionResponse = rateLimiterService.isAllowed(requestContext);

        if(!decisionResponse.allowed()){
            return ResponseEntity
                    .status(429)
                    .header("Retry-After", String.valueOf(decisionResponse.retryAfterTimeStamp))
                    .build();
        }

        Map<String, Object> body = new HashMap<>();
        body.put("tokenLeft", decisionResponse.tokensLeft);
        body.put("retryAfter", decisionResponse.retryAfterTimeStamp);
        body.put("requestAllowed", decisionResponse.allowed());

        return ResponseEntity.ok(body.toString());
    }

}
