package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shared_notes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SharedNote {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_room_id", nullable = false)
    private StudyRoom studyRoom;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Instant updatedAt;

    @PreUpdate
    @PrePersist
    void onSave() {
        this.updatedAt = Instant.now();
    }
}
