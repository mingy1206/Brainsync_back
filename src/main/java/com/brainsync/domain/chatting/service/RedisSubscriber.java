package com.brainsync.domain.chatting.service;

import com.brainsync.domain.chatting.entity.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisSubscriber implements MessageListener {

    private final ObjectMapper objectMapper;
    private final RedisTemplate redisTemplate;
    private final SimpMessageSendingOperations messagingTemplate;

    /**
     * Redis에서 메시지가 발행(Publish)되면 대기하고 있던 onMessage가 해당 메시지를 받아 처리한다.
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // 1. Redis에서 받은 문자열 메시지를 객체(String)로 가져옴
            String publishMessage = (String) redisTemplate.getStringSerializer().deserialize(message.getBody());

            // 2. JSON 문자열 -> ChatMessage 객체로 변환
            ChatMessage roomMessage = objectMapper.readValue(publishMessage, ChatMessage.class);

            // 3. Websocket 구독자에게 채팅 메시지 Send
            // /sub/chat/room/{roomId} 로 메시지를 보냄
            messagingTemplate.convertAndSend("/sub/chat/room/" + roomMessage.getRoomId(), roomMessage);

        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }
}