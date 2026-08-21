package com.campusconnect.controller;

import com.campusconnect.dto.FollowStatusResponse;
import com.campusconnect.model.User;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;
    private final UserRepository userRepository;

    @PostMapping("/{userId}/follow")
    public ResponseEntity<FollowStatusResponse> follow(Authentication auth, @PathVariable UUID userId) {
        return ResponseEntity.ok(followService.follow(auth.getName(), userId));
    }

    @DeleteMapping("/{userId}/follow")
    public ResponseEntity<FollowStatusResponse> unfollow(Authentication auth, @PathVariable UUID userId) {
        return ResponseEntity.ok(followService.unfollow(auth.getName(), userId));
    }

    @GetMapping("/{userId}/follow-status")
    public ResponseEntity<FollowStatusResponse> status(Authentication auth, @PathVariable UUID userId) {
        User me = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(followService.status(me.getId(), userId));
    }
}
