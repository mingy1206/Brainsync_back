package com.brainsync.api.auth.dto;

import com.brainsync.domain.auth.entity.User;

public record UserResponse(
        Long id,
        String name,
        String email,
        String profileImage
) {
    public static UserResponse of(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getProfileImage()
        );
    }
}