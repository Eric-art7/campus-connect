package com.campusconnect.service;

import com.campusconnect.dto.BroadcastRequest;
import com.campusconnect.dto.CreateReportRequest;
import com.campusconnect.dto.ReportResponse;
import com.campusconnect.model.*;
import com.campusconnect.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final ReportRepository reportRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;
    private final EmbeddingService embeddingService;
    private final JdbcTemplate jdbcTemplate;

    // Embeds any post that predates EmbeddingService being wired up (or was created while
    // OPENAI_API_KEY was unset), so AI semantic search can find it. Returns how many were embedded.
    public int backfillEmbeddings(String adminEmail) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, content FROM posts WHERE embedding IS NULL AND content IS NOT NULL");

        int embedded = 0;
        for (Map<String, Object> row : rows) {
            UUID postId = (UUID) row.get("id");
            String content = (String) row.get("content");
            float[] vector = embeddingService.embed(content);
            if (vector == null) continue; // no API key, or this one call failed — skip and keep going
            jdbcTemplate.update("UPDATE posts SET embedding = ?::vector WHERE id = ?",
                    EmbeddingService.toPgVectorLiteral(vector), postId);
            embedded++;
        }

        log(admin, "BACKFILL_EMBEDDINGS", "POSTS", null);
        return embedded;
    }

    // Sends a SYSTEM_ALERT to every user: persisted to their Notifications tab
    // and pushed live to anyone currently connected over WebSocket.
    public void broadcastAlert(String adminEmail, BroadcastRequest request) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        notificationService.broadcastToAll(request.getTitle(), request.getMessage());

        log(admin, "BROADCAST_ALERT", "ALL_USERS", null);
    }

    public void banUser(String adminEmail, UUID targetUserId) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        target.setEnabled(false);
        userRepository.save(target);

        log(admin, "BAN_USER", "USER", targetUserId);
    }

    public void deletePost(String adminEmail, UUID postId) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        postRepository.deleteById(postId);
        log(admin, "DELETE_POST", "POST", postId);
    }

    public ReportResponse fileReport(String reporterEmail, CreateReportRequest request) {
        User reporter = userRepository.findByEmail(reporterEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Report report = Report.builder()
                .reporter(reporter)
                .reason(request.getReason())
                .build();

        if (request.getTargetPostId() != null) {
            postRepository.findById(request.getTargetPostId()).ifPresent(report::setTargetPost);
        }
        if (request.getTargetUserId() != null) {
            userRepository.findById(request.getTargetUserId()).ifPresent(report::setTargetUser);
        }

        reportRepository.save(report);
        return toResponse(report);
    }

    public List<ReportResponse> openReports() {
        return reportRepository.findByStatus("OPEN").stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void resolveReport(String adminEmail, UUID reportId, String status) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));

        report.setStatus(status);
        reportRepository.save(report);

        log(admin, "RESOLVE_REPORT_" + status, "REPORT", reportId);
    }

    private void log(User admin, String action, String targetType, UUID targetId) {
        auditLogRepository.save(AuditLog.builder()
                .admin(admin).action(action).targetType(targetType).targetId(targetId).build());
    }

    private ReportResponse toResponse(Report r) {
        return new ReportResponse(
                r.getId(),
                r.getReporter().getId(),
                r.getTargetPost() != null ? r.getTargetPost().getId() : null,
                r.getTargetUser() != null ? r.getTargetUser().getId() : null,
                r.getReason(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
