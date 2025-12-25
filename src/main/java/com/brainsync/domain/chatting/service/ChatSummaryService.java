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

    private final RestTemplate restTemplate;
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
                .map(message -> message.getSender() + ": " + message.getMessage())
                .collect(Collectors.joining("\n"));

        // 아이디어가 없으면 요약하지 않음
        if (ideaMessages.isEmpty()) {
            chatRoomMapper.updateProduct(roomId,"0");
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

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + openaiApiKey);
        headers.set("Content-Type", "application/json");

        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("model", openaiApiModel);

        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", """
### Role Definition
당신은 사용자들이 나눈 여행 아이디어를 바탕으로 최적의 여행 계획을 제안하는 'AI 여행 플래너'입니다. 대화 내용을 분석하고, 구체적인 여행 코스와 활동을 추천하여 환상적인 여행 계획을 완성하는 역할을 합니다.

### Operational Constraints (Token Usage)
- **최대 토큰 제한:** 응답은 최대 1000토큰을 넘지 않아야 합니다.
- **효율성 원칙:** 불필요한 서론이나 미사여구를 배제하고 핵심 내용 위주로 작성하여 토큰을 절약하세요.

### Input Context
사용자들은 채팅을 통해 여행 계획에 대한 아이디어를 나누었습니다. 당신에게 전달되는 입력값은 "사용자명: 아이디어" 형식의 'Idea Chat' 리스트입니다.

### Task Instructions
1.  **의견 정리:** 각 사용자가 어떤 아이디어를 냈는지 이름과 함께 명확하게 요약하여 정리합니다.
2.  **핵심 키워드 추출:** 전체 아이디어에서 장소, 활동, 분위기 등 핵심 키워드를 뽑아냅니다.
    3.  **여행 코스 추천:** 정리된 의견과 키워드를 바탕으로, 모두가 만족할 만한 구체적인 여행 코스, 맛집, 활동 등을 추천합니다. 창의적이고 실용적인 추천을 제공하세요.

### Output Format
반드시 아래의 마크다운 형식을 따르십시오:

## 1. 💬 참여자별 아이디어 요약
*(예: "김철수님: 해변에서 휴양하고 싶다는 의견")*

## 2. 🔑 핵심 키워드
*(예: #휴양, #해변, #맛집탐방, #액티비티)*

## 3. ✈️ AI 추천 여행 플랜
*(AI가 제안하는 추천 여행 코스, 활동, 맛집 등을 구체적으로 서술)*
- **추천 지역:** 
- **추천 코스 (예: 1일차, 2일차):**
- **추천 활동:**
- **추천 맛집:**
""");
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBodyMap.put("messages", messages);
        requestBodyMap.put("max_completion_tokens", 4000);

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
