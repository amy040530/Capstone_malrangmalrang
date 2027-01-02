package com.malrang.careertinder.domain.user.dto;

import com.malrang.careertinder.domain.user.User;

public record UserResponse(Long userId, String email, String name) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName());
    }
}
