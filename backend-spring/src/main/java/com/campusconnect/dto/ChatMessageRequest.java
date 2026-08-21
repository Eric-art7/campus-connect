package com.campusconnect.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ChatMessageRequest {
    private UUID chatRoomId;
    private String content;
}
