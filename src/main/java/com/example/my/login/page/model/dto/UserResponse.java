package com.example.my.login.page.model.dto;

public class UserResponse {
    private String message;

    // ✅ Default constructor (required by Spring / Jackson)
    public UserResponse() {
    }

    // ✅ Constructor with message argument
    public UserResponse(String message) {
        this.message = message;
    }

    // ✅ Getter and Setter
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
