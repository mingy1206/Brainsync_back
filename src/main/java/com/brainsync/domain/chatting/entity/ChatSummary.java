package com.brainsync.domain.chatting.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@ToString
@Document(collection = "chat_summaries")
public class ChatSummary {

    @Id
    private String id;

    private String roomId;

    private String summary;

    public ChatSummary(String roomId, String summary) {
        this.roomId = roomId;
        this.summary = summary;
    }
}
