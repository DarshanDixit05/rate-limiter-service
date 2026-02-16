package com.rate_limiter.service.model;

public class RateLimitDecisionResponse {
    public long tokensLeft;
    public long retryAfterTimeStamp;
    boolean isRequestAllowed;

    public RateLimitDecisionResponse(long tokensLeft, long retryAfterTimeStamp, boolean isRequestAllowed){
        this.tokensLeft = tokensLeft;
        this.retryAfterTimeStamp = retryAfterTimeStamp;
        this.isRequestAllowed = isRequestAllowed;
    }

    public boolean allowed(){
        return isRequestAllowed;
    }
}
