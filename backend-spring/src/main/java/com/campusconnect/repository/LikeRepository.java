package com.campusconnect.repository;

import com.campusconnect.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LikeRepository extends JpaRepository<Like, Like.LikeId> {
    long countByPost_Id(UUID postId);
    Optional<Like> findByPost_IdAndUser_Id(UUID postId, UUID userId);
    boolean existsByPost_IdAndUser_Id(UUID postId, UUID userId);
}
