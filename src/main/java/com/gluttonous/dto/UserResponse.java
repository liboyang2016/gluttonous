package com.gluttonous.dto;

import com.gluttonous.model.User;
import com.gluttonous.model.UserRole;

public record UserResponse(Long id, String username, String phone, String loginProvider, String role, boolean admin, boolean wechatBound) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getPhone(),
                user.getLoginProvider().name(),
                user.getRole().name(),
                user.getRole() == UserRole.ADMIN,
                user.getWxOpenId() != null && !user.getWxOpenId().isBlank()
        );
    }
}
