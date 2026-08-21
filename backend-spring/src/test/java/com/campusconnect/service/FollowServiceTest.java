package com.campusconnect.service;

import com.campusconnect.dto.FollowStatusResponse;
import com.campusconnect.model.Follow;
import com.campusconnect.model.User;
import com.campusconnect.repository.FollowRepository;
import com.campusconnect.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowServiceTest {

    @Mock private FollowRepository followRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;

    private FollowService followService;
    private User follower;
    private User followee;

    @BeforeEach
    void setUp() {
        followService = new FollowService(followRepository, userRepository, notificationService);
        follower = User.builder().id(UUID.randomUUID()).email("ada@campus.edu").fullName("Ada").build();
        followee = User.builder().id(UUID.randomUUID()).email("bob@campus.edu").fullName("Bob").build();
    }

    @Test
    void follow_createsRelationshipAndNotifiesFollowee() {
        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(follower));
        when(userRepository.findById(followee.getId())).thenReturn(Optional.of(followee));
        when(followRepository.existsByFollower_IdAndFollowee_Id(follower.getId(), followee.getId()))
                .thenReturn(false, true); // false before saving, true when status() re-checks after

        FollowStatusResponse response = followService.follow("ada@campus.edu", followee.getId());

        verify(followRepository).save(any(Follow.class));
        verify(notificationService).notify(eq(followee), eq("NEW_FOLLOWER"), any());
        assertThat(response.isFollowing()).isTrue();
    }

    @Test
    void follow_isIdempotent_doesNotDuplicateOrRenotify() {
        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(follower));
        when(userRepository.findById(followee.getId())).thenReturn(Optional.of(followee));
        when(followRepository.existsByFollower_IdAndFollowee_Id(follower.getId(), followee.getId())).thenReturn(true);

        followService.follow("ada@campus.edu", followee.getId());

        verify(followRepository, never()).save(any());
        verify(notificationService, never()).notify(any(), any(), any());
    }

    @Test
    void follow_rejectsFollowingSelf() {
        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(follower));
        when(userRepository.findById(follower.getId())).thenReturn(Optional.of(follower));

        assertThatThrownBy(() -> followService.follow("ada@campus.edu", follower.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("yourself");
    }

    @Test
    void unfollow_removesExistingRelationship() {
        Follow existing = Follow.builder().follower(follower).followee(followee).build();

        when(userRepository.findByEmail("ada@campus.edu")).thenReturn(Optional.of(follower));
        when(followRepository.findByFollower_IdAndFollowee_Id(follower.getId(), followee.getId()))
                .thenReturn(Optional.of(existing));

        followService.unfollow("ada@campus.edu", followee.getId());

        verify(followRepository).delete(existing);
    }
}
