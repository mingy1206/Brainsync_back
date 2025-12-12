package com.brainsync.config.WebSocket; // 패키지명 확인!

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // ★ 이 어노테이션이 있어야 에러가 해결됩니다!
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 메시지 구독 요청 url -> /sub/chat/room/1
        config.enableSimpleBroker("/sub");
        // 메시지 발행 요청 url -> /pub/chat/message
        config.setApplicationDestinationPrefixes("/pub");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 프론트엔드에서 연결할 주소: ws://localhost:8080/ws-stomp
        registry.addEndpoint("/ws-stomp")
            .setAllowedOriginPatterns("*") // 모든 Origin 허용 (CORS)
            .withSockJS(); // SockJS 지원
    }
}