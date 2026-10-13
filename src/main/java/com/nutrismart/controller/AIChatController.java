package com.nutrismart.controller;

import com.nutrismart.service.AIChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(originPatterns = "*")
public class AIChatController {

    private final AIChatService aiChatService;

    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> chat(@RequestBody(required = false) Map<String, String> request) {
        String message = "";
        if (request != null && request.containsKey("message")) {
            message = request.get("message");
        }
        Map<String, Object> response = aiChatService.generateReply(message);
        return ResponseEntity.ok(response);
    }
}
