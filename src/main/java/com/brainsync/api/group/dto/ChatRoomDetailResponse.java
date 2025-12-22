package com.brainsync.api.group.dto;

import com.brainsync.domain.group.dto.ChatRoomDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "채팅방 상세 정보 응답")
public record ChatRoomDetailResponse(
        @Schema(description = "채팅방 ID", example = "1")
        Long id,

        @Schema(description = "채팅방 이름", example = "AI 스터디 그룹")
        String roomName,

        @Schema(description = "채팅방 초대 코드", example = "ABC123DE")
        String entryCode,

        @Schema(description = "채팅 종료 시간", example = "2025-12-12T15:00:00")
        LocalDateTime endChattingTime,

        @Schema(description = "생성된 AI 요약본 ID", example = "60c72b93d0a9b3a0a0f4e5f1")
        String productId
) {
    public static ChatRoomDetailResponse of(ChatRoomDto chatRoomDto) {
        return new ChatRoomDetailResponse(
                chatRoomDto.getRoomId(),
                chatRoomDto.getRoomName(),
                chatRoomDto.getEntryCode(),
                chatRoomDto.getEndChattingTime(),
                chatRoomDto.getProductId()
        );
    }
}

