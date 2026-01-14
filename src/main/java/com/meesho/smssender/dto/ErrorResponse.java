package com.meesho.smssender.dto;

import java.util.Map;

public class ErrorResponse {

    private final String status;
    private final Map<String, String> info;

    public ErrorResponse(String status, Map<String, String> info) {
        this.status = status;
        this.info = info;
    }

    public String getStatus() {
        return status;
    }

    public Map<String, String> getInfo() {
        return info;
    }
}
