package com.brainsync.domain.group.dto;

import com.brainsync.domain.chatting.entity.ChatRoom;
import com.brainsync.domain.chatting.enums.ChatRoomStateType;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ChatRoomDto {

    private final Long roomId;
    private final String roomName;
    private final LocalDateTime startChattingTime;
    private final ChatRoomStateType state;


    private ChatRoomDto(Long roomId, String roomName, LocalDateTime startChattingTime, ChatRoomStateType state) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.startChattingTime = startChattingTime;
        this.state = state;
    }

    public static ChatRoomDto of(ChatRoom chatRoom) {
        return new ChatRoomDto(chatRoom.getId(), chatRoom.getName(), chatRoom.getStartChattingTime(),
                chatRoom.getState());
    }
}
