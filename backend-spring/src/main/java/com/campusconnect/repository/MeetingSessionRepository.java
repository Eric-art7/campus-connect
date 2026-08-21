package com.campusconnect.repository;

import com.campusconnect.model.MeetingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MeetingSessionRepository extends JpaRepository<MeetingSession, UUID> {
}
