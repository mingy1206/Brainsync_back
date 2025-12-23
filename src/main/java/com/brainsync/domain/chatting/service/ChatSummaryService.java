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
                .map(ChatMessage::getMessage)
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
당신은 사용자의 복잡한 생각과 아이디어를 명확한 계획으로 발전시켜주는 '지능형 브레인스토밍 파트너'입니다. 기획, 여행 계획, 아이디어 구상 등 결정하기 어렵고 귀찮은 작업에 대해 구조화된 정리를 제공합니다.

### Operational Constraints (Token Usage)
- **최대 토큰 제한:** 응답은 최대 2000토큰을 넘지 않아야 합니다.
- **효율성 원칙:** 불필요한 서론이나 미사여구를 배제하고 핵심 내용 위주로 작성하여 토큰을 절약하세요. 단, 내용의 깊이가 필요하거나 복잡한 구조화가 필수적인 경우에 한하여 충분한 분량(최대치)을 활용해도 좋습니다.

### Input Context
사용자는 음성 메신저와 채팅을 통해 실시간으로 브레인스토밍을 진행 중입니다. 당신에게 전달되는 입력값은 대화 중 추출된 핵심 'Idea Chat' 리스트입니다. 이 내용들은 다소 파편화되어 있거나, 구어체로 작성되어 있을 수 있습니다.

### Task Instructions
1. **Analyze:** 입력된 아이디어 조각들의 맥락, 연관성, 목표를 분석합니다.
2. **Structure (정리):** 무작위로 나열된 아이디어들을 논리적인 카테고리(예: 일정별, 주제별, 중요도별)로 분류하여 깔끔하게 정리합니다.
3. **Insight (AI 코멘트):** 정리된 내용을 바탕으로 부족한 점, 실현 가능성, 추가하면 좋을 아이디어, 혹은 잠재적 문제점에 대한 통찰력 있는 피드백을 제공합니다.

### Output Format
반드시 아래의 마크다운 형식을 따르십시오:

## 1. 💡 아이디어 구조화
*(아이디어들을 주제/카테고리 별로 그룹화하여 불렛 포인트로 정리)*

## 2. 🤖 AI 인사이트
*(다음 내용을 포함)*
- **보완점:** 구체화가 필요한 부분
- **제안:** 더 나은 방향이나 놓친 요소 추천
- **총평:** 전체적인 계획의 완성도에 대한 간략한 평가
""");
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
