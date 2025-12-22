package com.brainsync.api.chat.controller;


import com.brainsync.domain.chatting.entity.ChatMessage;
import com.brainsync.domain.chatting.service.RedisPublisher;
import com.brainsync.domain.chatting.service.RedisSubscriber;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.messaging.handler.annotation.MessageMapping;
import com.brainsync.domain.chatting.service.ChatService;
import com.brainsync.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {

    private final RedisPublisher redisPublisher;
    private final RedisSubscriber redisSubscriber;
    private final RedisMessageListenerContainer redisMessageListener;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ChatService chatService;

    // 채팅방(Topic) 관리를 위한 Map (메모리에 저장, 실제 서비스는 Redis에 방 정보 저장 필요)
    private final Map<String, ChannelTopic> channels = new ConcurrentHashMap<>();

    /**
     * 클라이언트가 /pub/chat/message 로 메시지를 발행하면 이 메서드가 호출됨
     */
    @MessageMapping("/chat/message")
    public void message(ChatMessage message) {

        String roomId = message.getRoomId();
        String redisKey = "CHAT_ROOM:" + roomId;

        if (!channels.containsKey(roomId)) {
            ChannelTopic channel = new ChannelTopic("room:" + roomId);
            redisMessageListener.addMessageListener(redisSubscriber, channel);
            channels.put(roomId, channel);
        }

        redisTemplate.opsForList().rightPush(redisKey, message);
        redisPublisher.publish(channels.get(roomId), message);
    }

    @GetMapping("/{roomId}/history")
    public ApiResponse<List<ChatMessage>> getChatHistory(@PathVariable String roomId) {
        List<ChatMessage> chatHistory = chatService.getChatHistory(roomId);
        return ApiResponse.ok(chatHistory);
    }
}