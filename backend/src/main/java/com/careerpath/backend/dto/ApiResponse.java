package com.careerpath.backend.dto;

public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;

    public ApiResponse() {}

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Object getData() { return data; }

    public static ApiResponse success(String message) {
        ApiResponse r = new ApiResponse();
        r.success = true; r.message = message;
        return r;
    }

    public static ApiResponse success(String message, Object data) {
        ApiResponse r = new ApiResponse();
        r.success = true; r.message = message; r.data = data;
        return r;
    }

    public static ApiResponse error(String message) {
        ApiResponse r = new ApiResponse();
        r.success = false; r.message = message;
        return r;
    }
}
