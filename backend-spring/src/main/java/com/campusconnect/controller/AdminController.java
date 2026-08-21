package com.campusconnect.controller;

import com.campusconnect.dto.BroadcastRequest;
import com.campusconnect.dto.ReportResponse;
import com.campusconnect.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// All endpoints here require ROLE_ADMIN — enforced in SecurityConfig via
// .requestMatchers("/api/admin/**").hasRole("ADMIN")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/broadcast")
    public ResponseEntity<Void> broadcast(Authentication auth, @Valid @RequestBody BroadcastRequest request) {
        adminService.broadcastAlert(auth.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/backfill-embeddings")
    public ResponseEntity<Map<String, Integer>> backfillEmbeddings(Authentication auth) {
        int count = adminService.backfillEmbeddings(auth.getName());
        return ResponseEntity.ok(Map.of("embedded", count));
    }

    @PostMapping("/users/{userId}/ban")
    public ResponseEntity<Void> banUser(Authentication auth, @PathVariable UUID userId) {
        adminService.banUser(auth.getName(), userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Void> deletePost(Authentication auth, @PathVariable UUID postId) {
        adminService.deletePost(auth.getName(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportResponse>> openReports() {
        return ResponseEntity.ok(adminService.openReports());
    }

    @PostMapping("/reports/{reportId}/resolve")
    public ResponseEntity<Void> resolveReport(Authentication auth, @PathVariable UUID reportId,
                                               @RequestBody Map<String, String> body) {
        adminService.resolveReport(auth.getName(), reportId, body.getOrDefault("status", "RESOLVED"));
        return ResponseEntity.noContent().build();
    }
}
