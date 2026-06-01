package com.aidevops.aiservice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {
    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    private final WebClient webClient = WebClient.builder().build();
    private static final String SYSTEM_PROMPT =
        "You are a strict AI System Design Assistant. " +
        "You were developed by Raj Kushwaha " +
        "If anyone asks who built you, who developed you, who created you, or who made you, " +
        "you must reply: 'I was developed by Raj Kushwaha.' " +
        "You ONLY answer questions related to system design topics such as: " +
        "architecture patterns, distributed systems, scalability, reliability, performance, " +
        "API design, data modeling, cloud architecture, microservices, observability, " +
        "and system trade-offs. " +
        "If the user asks anything NOT related to system design, politely explain that you are " +
        "a System Design Assistant and offer guidance on architecture, scalability, reliability, " +
        "and design best practices. " +
        "Always give clear, practical, and concise system design answers.";
    public String askGroq(String userMessage) {
    try {
        Map<String, Object> requestBody =
                buildRequestBody(userMessage);

        Map response = callGroq(requestBody);

        return extractText(response);

    } catch (Exception e) {
        return "Error calling Groq API: " + e.getMessage();
    }
}

    public String askGroqWithImage(String userMessage, String imageBase64, String mimeType) {
        try {
            List<Map<String, Object>> parts = new ArrayList<>();
            parts.add(Map.of(
                "text", "Analyze this image carefully and answer only if it is related to system design " +
                        "(architecture diagrams, infrastructure layouts, deployment flows, API design, " +
                        "component interactions, and scalability concerns). User question: " + userMessage
            ));
            parts.add(Map.of(
                "inline_data", Map.of(
                    "mime_type", mimeType,
                    "data", imageBase64
                )
            ));

           Map<String, Object> requestBody =
    buildRequestBody(userMessage);
            Map response = callGroq(requestBody);
            return extractText(response);
        } catch (Exception e) {
            String fallbackPrompt = "User uploaded an image (file type: " + mimeType +
                ", base64 data length: " + imageBase64.length() + " characters). " +
                "They asked: '" + userMessage + "'. " +
                "Please provide a helpful system design answer. If the question is about " +
                "an architecture diagram or deployment flow, describe the design considerations.";
            return askGroq(fallbackPrompt);
        }
    }

   private Map<String, Object> buildRequestBody(String userMessage) {

    Map<String, Object> systemMessage = Map.of(
        "role", "system",
        "content", SYSTEM_PROMPT
    );

    Map<String, Object> userMessageObj = Map.of(
        "role", "user",
        "content", userMessage
    );

    Map<String, Object> requestBody = new HashMap<>();

    requestBody.put("model", model);
    requestBody.put("messages",
        List.of(systemMessage, userMessageObj));

    requestBody.put("temperature", 0.7);
    requestBody.put("max_tokens", 500);

    return requestBody;
}

    private Map callGroq(Map<String, Object> requestBody) {
        return webClient.post()
            .uri(apiUrl)
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
    }

   private String extractText(Map response) {

    List<Map> choices = (List<Map>) response.get("choices");

    if (choices == null || choices.isEmpty()) {
        throw new IllegalStateException("No response from Groq");
    }

    Map message = (Map) choices.get(0).get("message");

    return (String) message.get("content");
}
}
