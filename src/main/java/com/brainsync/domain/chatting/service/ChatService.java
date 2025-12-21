package com.brainsync.domain.chatting.service;

import com.brainsync.domain.chatting.entity.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public List<ChatMessage> getChatHistory(String roomId) {
        String redisKey = "CHAT_ROOM:" + roomId;
        List<Object> chatHistoryObjects = redisTemplate.opsForList().range(redisKey, 0, -1);

        if (chatHistoryObjects == null) {
            return List.of(); // Return empty list if no history exists
        }

        return chatHistoryObjects.stream()
                .map(obj -> objectMapper.convertValue(obj, ChatMessage.class))
                .collect(Collectors.toList());
    }
}
