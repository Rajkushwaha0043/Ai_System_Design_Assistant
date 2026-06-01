package com.aidevops.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
public class GatewayController {

    @Value("${chat.service.url}")
    private String chatServiceUrl;

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private final WebClient webClient = WebClient.builder().build();

    // Route chat requests to chat-service
    @PostMapping("/chat/ask")
    public Mono<ResponseEntity<Object>> chatAsk(@RequestBody Map<String, String> request) {
        return webClient.post()
            .uri(chatServiceUrl + "/chat/ask")
            .header("Content-Type", "application/json")
            .bodyValue(request)
            .retrieve()
            .toEntity(Object.class);
    }

    @PostMapping(value = "/chat/ask-with-image", consumes = "multipart/form-data")
    public Mono<ResponseEntity<Object>> chatAskWithImage(
            @RequestParam("question") String question,
            @RequestParam("image") org.springframework.web.multipart.MultipartFile image) {
        
        return Mono.fromCallable(() -> {
            org.springframework.core.io.ByteArrayResource resource = 
                new org.springframework.core.io.ByteArrayResource(image.getBytes()) {
                    @Override
                    public String getFilename() {
                        return image.getOriginalFilename();
                    }
                };
            
            org.springframework.util.MultiValueMap<String, Object> body = 
                new org.springframework.util.LinkedMultiValueMap<>();
            body.add("question", question);
            body.add("image", resource);
            
            return body;
        }).flatMap(body -> 
            webClient.post()
                .uri(chatServiceUrl + "/chat/ask-with-image")
                .contentType(org.springframework.http.MediaType.MULTIPART_FORM_DATA)
                .bodyValue(body)
                .retrieve()
                .toEntity(Object.class)
        );
    }

    @GetMapping("/chat/health")
    public Mono<ResponseEntity<Object>> chatHealth() {
        return webClient.get()
            .uri(chatServiceUrl + "/chat/health")
            .retrieve()
            .toEntity(Object.class);
    }

    // Route AI requests directly to ai-service
    @PostMapping("/ai/ask")
    public Mono<ResponseEntity<Object>> aiAsk(@RequestBody Map<String, String> request) {
        return webClient.post()
            .uri(aiServiceUrl + "/ai/ask")
            .header("Content-Type", "application/json")
            .bodyValue(request)
            .retrieve()
            .toEntity(Object.class);
    }

    @GetMapping("/ai/health")
    public Mono<ResponseEntity<Object>> aiHealth() {
        return webClient.get()
            .uri(aiServiceUrl + "/ai/health")
            .retrieve()
            .toEntity(Object.class);
    }

    // Gateway health check
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "api-gateway");
        response.put("status", "UP");
        response.put("port", "8080");
        response.put("chat-service", chatServiceUrl);
        response.put("ai-service", aiServiceUrl);
        return response;
    }

    // Serve chat UI from gateway - redirect to chat-service
    @GetMapping("/")
    public Mono<String> home() {
        return webClient.get()
            .uri(chatServiceUrl + "/")
            .retrieve()
            .bodyToMono(String.class)
            .onErrorReturn("<html><body style='background:#0f1117;color:#fff;font-family:Segoe UI;text-align:center;padding-top:20%'><h1>AI System Design Assistant</h1><p>Loading chat UI...</p><p style='color:#888'>Make sure chat-service is running on port 8081</p></body></html>");
    }
}