package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
public class StudyRoomResponse {
    private UUID id;
    private UUID groupId;
    private String title;
    private Instant scheduledAt;
    private String jitsiRoomName;
}
