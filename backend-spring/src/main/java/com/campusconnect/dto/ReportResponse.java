package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class ReportResponse {
    private UUID id;
    private UUID reporterId;
    private UUID targetPostId;
    private UUID targetUserId;
    private String reason;
    private String status;
    private Instant createdAt;
}
