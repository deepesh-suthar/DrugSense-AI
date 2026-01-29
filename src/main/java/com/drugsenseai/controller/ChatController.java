package com.drugsenseai.controller;

import com.drugsenseai.dto.ChatResponseDto;
import com.drugsenseai.model.ChatMessage;
import com.drugsenseai.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/send")
    public ResponseEntity<ChatResponseDto> sendMessage(
            @RequestParam("userId") Long userId,
            @RequestParam("message") String message,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {

        ChatResponseDto response = chatService.process(userId, message, image);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable Long userId) {
        List<ChatMessage> history = chatService.getLast24HoursHistory(userId);
        return ResponseEntity.ok(history);
    }
}
