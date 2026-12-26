package com.company.taskcenter.oss;

public class PresignedResult {
    private final String url;
    private final boolean expired;

    public PresignedResult(String url, boolean expired) {
        this.url = url;
        this.expired = expired;
    }

    public String getUrl() {
        return url;
    }

    public boolean isExpired() {
        return expired;
    }
}
