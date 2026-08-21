package com.campusconnect.repository;

import com.campusconnect.model.StudyGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GroupRepository extends JpaRepository<StudyGroup, UUID> {
}
