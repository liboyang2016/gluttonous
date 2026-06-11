package com.gluttonous.dto;

public record AuthResponse(String token, UserResponse user) {
}
