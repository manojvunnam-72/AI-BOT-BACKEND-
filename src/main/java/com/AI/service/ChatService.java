package com.AI.service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.AI.dto.openrouter.OpenRouterResponse;
import com.AI.entity.ChatHistory;
import com.AI.repository.ChatHistoryRepository;

import io.github.resilience4j.retry.annotation.Retry;

@Service
public class ChatService {
	
    private static final Logger log =
            LoggerFactory.getLogger(ChatService.class);

    private final WebClient webClient;
    private final ChatHistoryRepository repository;
    private final RedisTemplate<String, Object>
    redisTemplate;

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    public ChatService(
            WebClient webClient,
            ChatHistoryRepository repository,
            RedisTemplate<String, Object>
                    redisTemplate) {

        this.webClient = webClient;
        this.repository = repository;
        this.redisTemplate = redisTemplate;
    }
    @Retry(
            name = "chatRetry",
            fallbackMethod = "fallbackMethod"
    )
    public String askAI(
            String userMessage,
            String sessionId) {

        log.info("User Question : {}", userMessage);

        // Step 1: Get Previous Chat History
        List<ChatHistory> history =
                repository
                        .findTop10BySessionIdOrderByIdDesc(
                                sessionId
                        );
        // Step 2: Create Messages List
        List<Map<String, Object>> messages =
                new ArrayList<>();

        // Step 3: Convert DB Records to OpenRouter Format
        for (int i = history.size() - 1; i >= 0; i--) {

            ChatHistory chat = history.get(i);

            messages.add(
                    Map.of(
                            "role",
                            chat.getRole().equals("USER")
                                    ? "user"
                                    : "assistant",

                            "content",
                            chat.getMessage()
                            )
                    );
            
        }

        // Step 4: Add Current User Message
        messages.add(
                Map.of(
                        "role",
                        "user",
                        "content",
                        userMessage
                )
        );

        // Step 5: Create Request Body
        Map<String, Object> requestBody = Map.of(
                "model", "openai/gpt-4o-mini",
                "messages", messages
        );
        String cacheKey =
                "chat:" + userMessage;

        String cachedResponse =
                (String) redisTemplate
                        .opsForValue()
                        .get(cacheKey);

        if(cachedResponse != null) {

            log.info(
                    "Response found in Redis");

            return cachedResponse;
        }

   

        log.info("Calling OpenRouter API...");

        OpenRouterResponse response =
                webClient.post()
                        .uri(apiUrl)
                        .header(HttpHeaders.AUTHORIZATION,
                                "Bearer " + apiKey)
                        .header(HttpHeaders.CONTENT_TYPE,
                                MediaType.APPLICATION_JSON_VALUE)
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(OpenRouterResponse.class)
                        .block();

        log.info("Response received successfully");

        String answer = response
                .getChoices()
                .get(0)
                .getMessage()
                .getContent();
        redisTemplate
        .opsForValue()
        .set(
                cacheKey,
                answer
        );
        redisTemplate
        .opsForValue()
        .set(
                cacheKey,
                answer,
                Duration.ofHours(1)
        );
        ChatHistory userChat = new ChatHistory();

        userChat.setSessionId(sessionId);

        userChat.setRole("USER");

        userChat.setMessage(userMessage);

        userChat.setCreatedAt(LocalDateTime.now());

        repository.save(userChat);
        
        ChatHistory aiChat = new ChatHistory();

        aiChat.setSessionId(sessionId);

        aiChat.setRole("ASSISTANT");

        aiChat.setMessage(answer);

        aiChat.setCreatedAt(LocalDateTime.now());

        repository.save(aiChat);
       
      
        
        log.info("AI Response : {}", answer);

        return answer;
    }

    public String fallbackMethod(
            String userMessage,
            Exception ex) {

        log.error("All retry attempts failed", ex);

        return "AI Service is temporarily unavailable. Please try again later.";
    }
}