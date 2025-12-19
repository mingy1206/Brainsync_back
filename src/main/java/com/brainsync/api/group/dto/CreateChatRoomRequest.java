package com.brainsync.api.group.dto;

import com.brainsync.domain.chatting.enums.TimeLimitType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "채팅방 생성 요청")
public record CreateChatRoomRequest(
        @Schema(description = "채팅방 이름", example = "AI 스터디 그룹")
        @NotBlank(message = "채팅방 이름은 필수입니다")
        String name,

        @NotNull(message = "제한 시간은 필수입니다")
        TimeLimitType timeLimit
) {
}

