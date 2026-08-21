package com.campusconnect.repository;

import com.campusconnect.model.Follow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRepository extends JpaRepository<Follow, Follow.FollowId> {
    Optional<Follow> findByFollower_IdAndFollowee_Id(UUID followerId, UUID followeeId);
    boolean existsByFollower_IdAndFollowee_Id(UUID followerId, UUID followeeId);
    List<Follow> findByFollower_Id(UUID followerId);   // who I follow
    List<Follow> findByFollowee_Id(UUID followeeId);   // who follows me
    long countByFollowee_Id(UUID followeeId);
    long countByFollower_Id(UUID followerId);
}
