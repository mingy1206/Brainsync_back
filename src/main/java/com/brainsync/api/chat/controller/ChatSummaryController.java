package com.brainsync.api.chat.controller;

import com.brainsync.domain.chatting.entity.ChatSummary;
import com.brainsync.domain.chatting.service.ChatSummaryService;
import com.brainsync.global.response.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat-summary")
@RequiredArgsConstructor
public class ChatSummaryController {

    private final ChatSummaryService chatSummaryService;

    @PostMapping("/{roomId}")
    public ResponseEntity<Void> createChatSummary(@PathVariable Long roomId) throws JsonProcessingException {
        chatSummaryService.createChatSummary(roomId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{summaryId}")
    public ApiResponse<ChatSummary> getChatSummary(@PathVariable String summaryId) {
        ChatSummary summary = chatSummaryService.getSummary(summaryId);
        return ApiResponse.ok(summary);
    }
}
