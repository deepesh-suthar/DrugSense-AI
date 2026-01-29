package com.drugsenseai.dto;

// You can add Lombok's @Data annotation or add getters/setters manually
public class MessageRequest {
    private Long userId;
    private String message;

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}