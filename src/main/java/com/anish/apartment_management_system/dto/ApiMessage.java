package com.anish.apartment_management_system.dto;

import java.util.Map;

public class ApiMessage {
    private String message;
    private Map<String, Object> data;

    public ApiMessage(String message) {
        this.message = message;
    }

    public ApiMessage(String message, Map<String, Object> data) {
        this.message = message;
        this.data = data;
    }

    public String getMessage() { return message; }
    public Map<String, Object> getData() { return data; }
}
