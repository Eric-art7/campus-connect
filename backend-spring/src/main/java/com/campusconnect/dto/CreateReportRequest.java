package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateReportRequest {
    private UUID targetPostId;
    private UUID targetUserId;
    @NotBlank
    private String reason;
}
