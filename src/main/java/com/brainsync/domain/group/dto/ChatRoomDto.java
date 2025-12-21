package com.brainsync.domain.group.dto;

import com.brainsync.domain.chatting.entity.ChatRoom;
import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import com.brainsync.domain.chatting.enums.TimeLimitType;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ChatRoomDto {

    private final Long roomId;
    private final String roomName;
    private final String entryCode;
    private final LocalDateTime startChattingTime;
    private final LocalDateTime endChattingTime;
    private final ChatRoomStateType state;
    private final String productId;


    private ChatRoomDto(Long roomId, String roomName, String entryCode, LocalDateTime startChattingTime, LocalDateTime endChattingTime, ChatRoomStateType state, String productId) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.entryCode = entryCode;
        this.startChattingTime = startChattingTime;
        this.endChattingTime = endChattingTime;
        this.state = state;
        this.productId = productId;
    }

    public static ChatRoomDto of(ChatRoom chatRoom) {
        LocalDateTime start = chatRoom.getStartChattingTime();
        TimeLimitType limit = chatRoom.getTimeLimit();
        LocalDateTime end = computeEndTime(start, limit);
        ChatRoomStateType computedState = computeState(start, end);
        return new ChatRoomDto(chatRoom.getId(), chatRoom.getName(), chatRoom.getEntryCode(), start, end, computedState, chatRoom.getProduct());
    }

    private static LocalDateTime computeEndTime(LocalDateTime startTime, TimeLimitType timeLimit) {
        if (startTime == null || timeLimit == null) {
            return null;
        }

        Duration duration;
        switch (timeLimit) {
            case ONE_MIN:
                duration = Duration.ofMinutes(1);
                break;
            case THREE_MIN:
                duration = Duration.ofMinutes(3);
                break;
            case TEN_MIN:
                duration = Duration.ofMinutes(10);
                break;
            case THIRTY_MIN:
                duration = Duration.ofMinutes(30);
                break;
            case SIXTY_MIN:
                duration = Duration.ofMinutes(60);
                break;
            default:
                duration = Duration.ZERO;
        }
        return startTime.plus(duration);
    }

    private static ChatRoomStateType computeState(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null) {
            return ChatRoomStateType.WAITING;
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(startTime)) {
            return ChatRoomStateType.WAITING;
        }

        if (endTime == null) {
            return ChatRoomStateType.PROGRESS;
        }

        if (now.isBefore(endTime)) {
            return ChatRoomStateType.PROGRESS;
        }

        return ChatRoomStateType.DONE;
    }
}
