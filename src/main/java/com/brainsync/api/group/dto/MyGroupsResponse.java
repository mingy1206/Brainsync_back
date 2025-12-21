package com.brainsync.api.group.dto;

import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import com.brainsync.domain.group.dto.ChatRoomDto;
import java.time.LocalDateTime;

public record MyGroupsResponse(
        Long id,
        String name,
        String entryCode,
        LocalDateTime startChattingTime,
        LocalDateTime endChattingTime,
        ChatRoomStateType stateType,
        String productId
) {
    public static MyGroupsResponse of(ChatRoomDto chatRoomDto) {
        return new MyGroupsResponse(
                chatRoomDto.getRoomId(),
                chatRoomDto.getRoomName(),
                chatRoomDto.getEntryCode(),
                chatRoomDto.getStartChattingTime(),
                chatRoomDto.getEndChattingTime(),
                chatRoomDto.getState(),
                chatRoomDto.getProductId()
        );
    }
}
