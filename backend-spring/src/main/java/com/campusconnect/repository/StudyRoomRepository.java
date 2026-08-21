package com.campusconnect.repository;

import com.campusconnect.model.StudyRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudyRoomRepository extends JpaRepository<StudyRoom, UUID> {
    List<StudyRoom> findByGroup_Id(UUID groupId);
}
