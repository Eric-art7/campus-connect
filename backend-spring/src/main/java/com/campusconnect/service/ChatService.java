package com.campusconnect.service;

import com.campusconnect.dto.ChatMessageRequest;
import com.campusconnect.dto.ChatMessageResponse;
import com.campusconnect.model.ChatRoom;
import com.campusconnect.model.Message;
import com.campusconnect.model.User;
import com.campusconnect.repository.ChatRoomRepository;
import com.campusconnect.repository.MessageRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public ChatMessageResponse saveMessage(String senderEmail, ChatMessageRequest request) {
        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        ChatRoom room = chatRoomRepository.findById(request.getChatRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Chat room not found"));

        Message message = Message.builder()
                .chatRoom(room)
                .sender(sender)
                .content(request.getContent())
                .build();
        messageRepository.save(message);

        return new ChatMessageResponse(message.getId(), room.getId(), sender.getId(),
                sender.getFullName(), message.getContent(), message.getSentAt());
    }

    public List<ChatMessageResponse> history(UUID chatRoomId) {
        return messageRepository.findByChatRoom_IdOrderBySentAtAsc(chatRoomId).stream()
                .map(m -> new ChatMessageResponse(m.getId(), chatRoomId, m.getSender().getId(),
                        m.getSender().getFullName(), m.getContent(), m.getSentAt()))
                .collect(Collectors.toList());
    }
}
