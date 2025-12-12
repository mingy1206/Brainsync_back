package com.brainsync.api.group.dto;

import com.brainsync.domain.group.dto.ChatRoomDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "채팅방 상세 정보 응답")
public record ChatRoomDetailResponse(
        @Schema(description = "채팅방 ID", example = "1")
        Long id,

        @Schema(description = "채팅방 이름", example = "AI 스터디 그룹")
        String name,

        @Schema(description = "채팅 종료 시간", example = "2025-12-12T15:00:00")
        LocalDateTime endChattingTime
) {
    public static ChatRoomDetailResponse of(ChatRoomDto chatRoomDto) {
        return new ChatRoomDetailResponse(
                chatRoomDto.getRoomId(),
                chatRoomDto.getRoomName(),
                chatRoomDto.getEndChattingTime()
        );
    }
}

