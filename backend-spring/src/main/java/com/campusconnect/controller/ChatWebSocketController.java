package com.campusconnect.controller;

import com.campusconnect.dto.ChatMessageRequest;
import com.campusconnect.dto.ChatMessageResponse;
import com.campusconnect.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // Client sends to /app/chat.send, broadcast goes to /topic/room.{chatRoomId}
    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageRequest request, Authentication authentication) {
        ChatMessageResponse saved = chatService.saveMessage(authentication.getName(), request);
        messagingTemplate.convertAndSend("/topic/room." + request.getChatRoomId(), saved);
    }
}
