package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class CreateStudyRoomRequest {
    private UUID groupId;
    @NotBlank
    private String title;
    private Instant scheduledAt;
}
