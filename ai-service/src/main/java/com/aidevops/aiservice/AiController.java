package com.aidevops.aiservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import java.util.Base64;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")
public class AiController {

    @Autowired
    private GroqService groqService;

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody Map<String, String> request) {
        String question = request.getOrDefault("question", "What is system design?");
        String answer = groqService.askGroq(question);
        Map<String, String> response = new HashMap<>();
        response.put("question", question);
        response.put("answer", answer);
        response.put("service", "ai-service");
        return response;
    }

    @PostMapping("/ask-with-image")
    public Map<String, String> askWithImage(
            @RequestParam("question") String question,
            @RequestParam("image") MultipartFile image) {
        try {
            String base64Image = Base64.getEncoder()
                .encodeToString(image.getBytes());
            String mimeType = image.getContentType();
            String answer = groqService.askGroqWithImage(
                question, base64Image, mimeType);
            Map<String, String> response = new HashMap<>();
            response.put("question", question);
            response.put("answer", answer);
            response.put("image", image.getOriginalFilename());
            response.put("service", "ai-service");
            return response;
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return error;
        }
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "ai-service");
        response.put("status", "UP");
        response.put("port", "8082");
        return response;
    }
}
