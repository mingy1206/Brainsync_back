package com.brainsync.api.group.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "채팅방 참여 요청")
public record JoinChatRoomRequest(
        @Schema(description = "채팅방 입장 코드", example = "ABC12345")
        @NotBlank(message = "입장 코드는 필수입니다")
        String entryCode,

        @Schema(description = "사용자 ID", example = "1")
        @NotNull(message = "사용자 ID는 필수입니다")
        Long userId
) {
}

