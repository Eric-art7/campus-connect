package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CommentResponse {
    private UUID id;
    private UUID authorId;
    private String authorName;
    private String content;
    private Instant createdAt;
}
