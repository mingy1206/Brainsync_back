package com.brainsync.api.group.dto;

import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import com.brainsync.domain.group.dto.ChatRoomDto;
import java.time.LocalDateTime;

public record MyGroupsResponse(
        Long id,
        String name,
        LocalDateTime startChattingTime,
        LocalDateTime endChattingTime,
        ChatRoomStateType stateType
) {
    public static MyGroupsResponse of(ChatRoomDto chatRoomDto) {
        return new MyGroupsResponse(chatRoomDto.getRoomId(), chatRoomDto.getRoomName(),
                chatRoomDto.getStartChattingTime(), chatRoomDto.getEndChattingTime(), chatRoomDto.getState());
    }
}
