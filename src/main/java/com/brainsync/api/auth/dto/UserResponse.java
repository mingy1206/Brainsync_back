package com.brainsync.api.auth.dto;

import java.time.format.DateTimeFormatter;

import com.brainsync.domain.auth.entity.User;

public record UserResponse(
        Long id,
        String name,
        String email,
        String createdAt
) {
    public static UserResponse of(User user) {
    	String formattedDate = user.getCreatedAt()
    		    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                formattedDate
        );
    }
}