package com.student.dto;

import lombok.Data;

@Data
public class ApiResponse {

    private boolean success;   // was the operation successful?
    private String message;    // human-readable explanation
    private Object data;       // actual payload — student, list, or null

    // Constructor when you have data to return

    public ApiResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }


    // Constructor when there is no data (just success/fail + message)
    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.data = null;
    }



}
