package com.aidevops.chatservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.*;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private final WebClient webClient = WebClient.builder().build();

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody Map<String, String> request) {
        try {
            Map response = webClient.post()
                .uri(aiServiceUrl + "/ai/ask")
                .header("Content-Type", "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return response;
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("answer", "Sorry, AI service is unavailable. Please try again.");
            return error;
        }
    }

    @PostMapping("/ask-with-image")
    public Map<String, String> askWithImage(
            @RequestParam("question") String question,
            @RequestParam("image") MultipartFile image) {
        try {
            byte[] imageBytes = image.getBytes();
            ByteArrayResource imageResource = new ByteArrayResource(imageBytes) {
                @Override
                public String getFilename() {
                    return image.getOriginalFilename();
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("question", question);
            body.add("image", imageResource);

            Map response = webClient.post()
                .uri(aiServiceUrl + "/ai/ask-with-image")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(body))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return response;
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("answer", "Sorry, image analysis failed. Please try again.");
            return error;
        }
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "chat-service");
        response.put("status", "UP");
        response.put("port", "8081");
        return response;
    }
}