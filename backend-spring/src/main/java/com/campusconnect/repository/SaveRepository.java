package com.campusconnect.repository;

import com.campusconnect.model.Save;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SaveRepository extends JpaRepository<Save, Save.SaveId> {
    Optional<Save> findByPost_IdAndUser_Id(UUID postId, UUID userId);
    boolean existsByPost_IdAndUser_Id(UUID postId, UUID userId);
    Page<Save> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
