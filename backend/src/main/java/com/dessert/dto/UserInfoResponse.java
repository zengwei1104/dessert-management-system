package com.dessert.dto;

import java.time.LocalDateTime;

public class UserInfoResponse {
    private String username;
    private LocalDateTime createdAt;

    public UserInfoResponse(String username, LocalDateTime createdAt) {
        this.username = username;
        this.createdAt = createdAt;
    }

    public String getUsername() { return username; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}