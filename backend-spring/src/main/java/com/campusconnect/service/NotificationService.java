package com.campusconnect.service;

import com.campusconnect.dto.BroadcastAlertPayload;
import com.campusconnect.dto.NotificationResponse;
import com.campusconnect.model.Notification;
import com.campusconnect.model.User;
import com.campusconnect.repository.NotificationRepository;
import com.campusconnect.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void notify(User user, String type, String payload) {
        notificationRepository.save(Notification.builder().user(user).type(type).payload(payload).build());
    }

    // Admin broadcast: writes a SYSTEM_ALERT notification row for every user (so it's there
    // when they next open the Notifications tab, even offline) and pushes it live over
    // WebSocket to anyone currently connected, so it shows instantly without a refresh.
    public void broadcastToAll(String title, String message) {
        BroadcastAlertPayload alert = new BroadcastAlertPayload(title, message, Instant.now());
        String payloadJson = serialize(alert);

        List<User> allUsers = userRepository.findAll();
        List<Notification> notifications = allUsers.stream()
                .map(user -> Notification.builder().user(user).type("SYSTEM_ALERT").payload(payloadJson).build())
                .collect(Collectors.toList());
        notificationRepository.saveAll(notifications);

        messagingTemplate.convertAndSend("/topic/broadcast", alert);
    }

    private String serialize(BroadcastAlertPayload alert) {
        try {
            return objectMapper.writeValueAsString(alert);
        } catch (Exception e) {
            return alert.getMessage();
        }
    }

    public List<NotificationResponse> list(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(user.getId()).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getType(), n.getPayload(), n.isRead(), n.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public void markRead(java.util.UUID notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }
}
