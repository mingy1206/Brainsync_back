package com.brainsync.domain.group.entity;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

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
