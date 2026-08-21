package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

// Pushed live over WebSocket to /topic/broadcast, and also what NotificationResponse.payload
// deserializes into for SYSTEM_ALERT notifications.
@Data
@AllArgsConstructor
public class BroadcastAlertPayload {
    private String title;
    private String message;
    private Instant sentAt;
}
