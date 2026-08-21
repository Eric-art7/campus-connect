package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class ChatMessageResponse {
    private UUID id;
    private UUID chatRoomId;
    private UUID senderId;
    private String senderName;
    private String content;
    private Instant sentAt;
}
