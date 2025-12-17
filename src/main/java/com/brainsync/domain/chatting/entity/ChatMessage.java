package com.brainsync.domain.chatting.entity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ChatMessage {
    private String roomId;    // 방 번호
    private String sender;    // 보낸 사람 (닉네임)
    private String message;   // 메시지 내용
    private String type;      // 메시지 타입 (text, idea 등)
}