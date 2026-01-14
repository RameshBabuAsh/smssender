package com.meesho.smssender.dto;

public class SmsResponse {
    private final String status;
    private final String info;

    public SmsResponse(String status, String info) {
        this.status = status;
        this.info = info;
    }

    public String getStatus() {
        return status;
    }

    public String getInfo() {
        return info;
    }
}