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
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final RedisPublisher redisPublisher;
    private final RedisSubscriber redisSubscriber;
    private final RedisMessageListenerContainer redisMessageListener;
    private final RedisTemplate<String, Object> redisTemplate;

    // 채팅방(Topic) 관리를 위한 Map (메모리에 저장, 실제 서비스는 Redis에 방 정보 저장 필요)
    private final Map<String, ChannelTopic> channels = new ConcurrentHashMap<>();

    /**
     * 클라이언트가 /pub/chat/message 로 메시지를 발행하면 이 메서드가 호출됨
     */
    @MessageMapping("/chat/message")
    public void message(ChatMessage message) {

        String roomId = message.getRoomId();
        String redisKey = "CHAT_ROOM:" + roomId;

        // 1. 해당 방의 토픽이 없으면 새로 생성하고 리스너 추가
        // (즉, 채팅방이 처음 생성되거나 서버가 재시작된 경우 처리)
        if (!channels.containsKey(roomId)) {
            ChannelTopic channel = new ChannelTopic("room:" + roomId);
            redisMessageListener.addMessageListener(redisSubscriber, channel);
            channels.put(roomId, channel);
        }

        // 2. Redis에 채팅 메시지 저장 (List 자료구조 사용)
        redisTemplate.opsForList().rightPush(redisKey, message);

        // 3. Redis로 메시지 발행 -> RedisSubscriber가 받아서 WebSocket으로 뿌림
        redisPublisher.publish(channels.get(roomId), message);
    }
}