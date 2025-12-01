package com.brainsync.domain.group.entity;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoomUser {
    private Long id;
    private Long usersId;         // FK
    private Long chattingRoomsId; // FK
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
