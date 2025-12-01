package com.brainsync.domain.auth.entity;

import lombok.*;
import lombok.ToString;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id; //PK
    private String name;
    private String email;
    private String password;
    private String profileImage;
    private LocalDate birthDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
