package com.brainsync.domain.chatting.entity;
import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import com.brainsync.domain.chatting.enums.TimeLimitType;
import lombok.*;
import lombok.ToString;
import java.time.LocalDateTime;
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoom {
    private Long id;
    private String entryCode;
    private LocalDateTime startChattingTime;
    private TimeLimitType timeLimit; // ENUM
    private ChatRoomStateType state; // ENUM
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
