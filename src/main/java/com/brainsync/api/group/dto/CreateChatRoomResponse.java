package com.brainsync.api.group.dto;

import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import com.brainsync.domain.chatting.enums.TimeLimitType;
import com.brainsync.domain.chatting.entity.ChatRoom;
import com.brainsync.domain.group.dto.ChatRoomDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "채팅방 생성 응답")
public record CreateChatRoomResponse(
        @Schema(description = "채팅방 ID", example = "1")
        Long id,

        @Schema(description = "입장 코드 (8자리)", example = "aB3dE9fG")
        String entryCode,

        @Schema(description = "채팅방 이름", example = "AI 스터디 그룹")
        String name,

        @Schema(description = "채팅 시작 시간", example = "2025-12-12T14:00:00")
        LocalDateTime startChattingTime,

        @Schema(description = "채팅 끝 시간", example = "2025-12-12T14:00:00")
        LocalDateTime endChattingTime
) {
    public static CreateChatRoomResponse of(ChatRoomDto chatRoomDto) {
        return new CreateChatRoomResponse(
                chatRoomDto.getRoomId(),
                chatRoomDto.getRoomName(),
                chatRoomDto.getEntryCode(),
                chatRoomDto.getStartChattingTime(),
                chatRoomDto.getEndChattingTime()
        );
    }
}

