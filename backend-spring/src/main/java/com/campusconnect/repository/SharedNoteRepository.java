package com.campusconnect.repository;

import com.campusconnect.model.SharedNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SharedNoteRepository extends JpaRepository<SharedNote, UUID> {
    Optional<SharedNote> findByStudyRoom_Id(UUID studyRoomId);
}
