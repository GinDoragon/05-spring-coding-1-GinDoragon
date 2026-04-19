package com.example.shortener.messages;

public class CreateRedirectRequest {
    private String longUrl;
    private String vipKey;
    private Long timeToLive;
    private String timeToLiveUnit;

    public CreateRedirectRequest() {
    }

    public CreateRedirectRequest(String longUrl) {
        this.longUrl = longUrl;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
    }

    public String getVipKey() {
        return vipKey;
    }

    public void setVipKey(String vipKey) {
        this.vipKey = vipKey;
    }

    public Long getTimeToLive() {
        return timeToLive;
    }

    public void setTimeToLive(Long timeToLive) {
        this.timeToLive = timeToLive;
    }

    public String getTimeToLiveUnit() {
        return timeToLiveUnit;
    }

    public void setTimeToLiveUnit(String timeToLiveUnit) {
        this.timeToLiveUnit = timeToLiveUnit;
    }
}
