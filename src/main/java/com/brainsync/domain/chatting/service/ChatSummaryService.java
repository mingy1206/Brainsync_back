package com.brainsync.domain.chatting.service;

import com.brainsync.domain.chatting.entity.ChatMessage;
import com.brainsync.domain.chatting.entity.ChatSummary;
import com.brainsync.domain.chatting.mapper.ChatRoomMapper;
import com.brainsync.domain.chatting.repository.ChatSummaryRepository;
import com.brainsync.global.exception.EntityNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatSummaryService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ChatSummaryRepository chatSummaryRepository;
    private final ChatRoomMapper chatRoomMapper;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key}")
    private String openaiApiKey;

    @Value("${openai.api.url}")
    private String openaiApiUrl;

    @Value("${openai.api.model}")
    private String openaiApiModel;

    public void createChatSummary(Long roomId) throws JsonProcessingException {
        String redisKey = "CHAT_ROOM:" + roomId;
        List<Object> chatHistoryObjects = redisTemplate.opsForList().range(redisKey, 0, -1);

        List<ChatMessage> chatHistory = chatHistoryObjects.stream()
                .map(obj -> objectMapper.convertValue(obj, ChatMessage.class))
                .collect(Collectors.toList());

        String ideaMessages = chatHistory.stream()
                .filter(message -> "idea".equalsIgnoreCase(message.getType()))
                .map(ChatMessage::getMessage)
                .collect(Collectors.joining("\n"));

        // 아이디어가 없으면 요약하지 않음
        if (ideaMessages.isEmpty()) {
            return;
        }

        String summary = callOpenAiApi(ideaMessages);

        ChatSummary chatSummary = new ChatSummary(roomId.toString(), summary);
        ChatSummary savedSummary = chatSummaryRepository.save(chatSummary);

        chatRoomMapper.updateProduct(roomId, savedSummary.getId());
    }

    public ChatSummary getSummary(String summaryId) {
        return chatSummaryRepository.findById(summaryId)
                .orElseThrow(() -> new EntityNotFoundException("요약본을 찾을 수 없습니다: " + summaryId));
    }

    private String callOpenAiApi(String prompt) throws JsonProcessingException {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + openaiApiKey);
        headers.set("Content-Type", "application/json");

        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("model", openaiApiModel);

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are an AI assistant specializing in summarization. Summarize the key ideas from the following chat messages. Be concise, but feel free to use up to 2000 tokens to provide a comprehensive summary if the source text is long or detailed.");
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBodyMap.put("messages", messages);
        requestBodyMap.put("max_completion_tokens", 2000);

        String requestBody = objectMapper.writeValueAsString(requestBodyMap);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(openaiApiUrl, entity, String.class);

        // Parse the response to get the summary
        try {
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (JsonProcessingException e) {
            // Handle parsing exception
            return "Error parsing OpenAI response";
        }
    }
}
