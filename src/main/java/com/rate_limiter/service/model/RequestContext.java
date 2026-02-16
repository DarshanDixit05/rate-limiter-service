package com.rate_limiter.service.model;

public class RequestContext {
    private String userId;
    private String ip;
    private String endpoint;
    private String clientType;

    public RequestContext(String userId, String ip, String endpoint, String clientType) {
        this.userId = userId;
        this.ip = ip;
        this.endpoint = endpoint;
        this.clientType = clientType;
    }

    public String getUserId() {
        return userId;
    }

    public String getIp() {
        return ip;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getClientType() {
        return clientType;
    }
}
