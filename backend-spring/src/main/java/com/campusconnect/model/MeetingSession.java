package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "meeting_sessions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MeetingSession {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_room_id", nullable = false)
    private StudyRoom studyRoom;

    @Column(nullable = false)
    private String jitsiRoomName;

    private Instant startedAt;
    private Instant endedAt;
}
