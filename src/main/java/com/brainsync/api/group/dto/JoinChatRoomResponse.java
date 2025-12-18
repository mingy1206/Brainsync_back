package com.brainsync.api.group.dto;

import com.brainsync.domain.group.dto.ChatRoomDto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "채팅방 참여 응답")
public record JoinChatRoomResponse(
        @Schema(description = "채팅방 ID")
        Long roomId,

        @Schema(description = "채팅방 이름")
        String roomName,

        @Schema(description = "입장 코드")
        String entryCode
) {
    public static JoinChatRoomResponse of(ChatRoomDto chatRoomDto) {
        return new JoinChatRoomResponse(
                chatRoomDto.getRoomId(),
                chatRoomDto.getRoomName(),
                chatRoomDto.getEntryCode()
        );
    }
}

