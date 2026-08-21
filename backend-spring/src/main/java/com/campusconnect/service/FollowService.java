package com.campusconnect.service;

import com.campusconnect.dto.FollowStatusResponse;
import com.campusconnect.model.Follow;
import com.campusconnect.model.User;
import com.campusconnect.repository.FollowRepository;
import com.campusconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public FollowStatusResponse follow(String followerEmail, UUID followeeId) {
        User follower = userRepository.findByEmail(followerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        User followee = userRepository.findById(followeeId)
                .orElseThrow(() -> new IllegalArgumentException("User to follow not found"));

        if (follower.getId().equals(followeeId)) {
            throw new IllegalArgumentException("You can't follow yourself");
        }

        if (!followRepository.existsByFollower_IdAndFollowee_Id(follower.getId(), followeeId)) {
            followRepository.save(Follow.builder().follower(follower).followee(followee).build());
            notificationService.notify(followee, "NEW_FOLLOWER", follower.getFullName() + " started following you");
        }

        return status(follower.getId(), followeeId);
    }

    public FollowStatusResponse unfollow(String followerEmail, UUID followeeId) {
        User follower = userRepository.findByEmail(followerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        followRepository.findByFollower_IdAndFollowee_Id(follower.getId(), followeeId)
                .ifPresent(followRepository::delete);

        return status(follower.getId(), followeeId);
    }

    public FollowStatusResponse status(UUID followerId, UUID followeeId) {
        boolean following = followRepository.existsByFollower_IdAndFollowee_Id(followerId, followeeId);
        long followerCount = followRepository.countByFollowee_Id(followeeId);
        long followingCount = followRepository.countByFollower_Id(followeeId);
        return new FollowStatusResponse(following, followerCount, followingCount);
    }
}
