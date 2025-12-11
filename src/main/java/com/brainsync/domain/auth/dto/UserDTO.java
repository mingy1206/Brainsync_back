package com.brainsync.domain.auth.dto;

import com.brainsync.domain.auth.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UserDTO(
        Long id,
        String name,
        String email,
        String profileImage,
        LocalDate birthDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserDTO of(User user) {
        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getProfileImage(),
                user.getBirthDate(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public User toEntity() {
        return User.builder()
                .id(this.id)
                .name(this.name)
                .email(this.email)
                .profileImage(this.profileImage)
                .birthDate(this.birthDate)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .build();
    }
}