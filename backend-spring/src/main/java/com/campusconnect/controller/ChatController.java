package com.campusconnect.controller;

import com.campusconnect.dto.ChatMessageResponse;
import com.campusconnect.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/rooms/{chatRoomId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> history(@PathVariable UUID chatRoomId) {
        return ResponseEntity.ok(chatService.history(chatRoomId));
    }
}
