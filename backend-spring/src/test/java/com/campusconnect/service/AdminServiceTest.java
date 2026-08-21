package com.campusconnect.service;

import com.campusconnect.dto.BroadcastRequest;
import com.campusconnect.dto.CreateReportRequest;
import com.campusconnect.dto.ReportResponse;
import com.campusconnect.model.AuditLog;
import com.campusconnect.model.User;
import com.campusconnect.repository.AuditLogRepository;
import com.campusconnect.repository.PostRepository;
import com.campusconnect.repository.ReportRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PostRepository postRepository;
    @Mock private ReportRepository reportRepository;
    @Mock private AuditLogRepository auditLogRepository;
    @Mock private NotificationService notificationService;
    @Mock private EmbeddingService embeddingService;
    @Mock private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    private AdminService adminService;

    private User admin;
    private User targetUser;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(userRepository, postRepository, reportRepository, auditLogRepository,
                notificationService, embeddingService, jdbcTemplate);
        admin = User.builder().id(UUID.randomUUID()).email("admin@campus.edu").fullName("Admin").build();
        targetUser = User.builder().id(UUID.randomUUID()).email("bad@campus.edu").fullName("Bad Actor").enabled(true).build();
    }

    @Test
    void broadcastAlert_delegatesToNotificationServiceAndWritesAuditLog() {
        when(userRepository.findByEmail("admin@campus.edu")).thenReturn(Optional.of(admin));

        BroadcastRequest request = new BroadcastRequest();
        request.setTitle("Campus closure");
        request.setMessage("Classes are cancelled tomorrow due to weather.");

        adminService.broadcastAlert("admin@campus.edu", request);

        verify(notificationService).broadcastToAll("Campus closure", "Classes are cancelled tomorrow due to weather.");
        verify(auditLogRepository).save(argThat((AuditLog log) ->
                log.getAction().equals("BROADCAST_ALERT") && log.getTargetType().equals("ALL_USERS")));
    }

    @Test
    void broadcastAlert_unknownAdmin_throwsAndNeverBroadcasts() {
        when(userRepository.findByEmail("ghost@campus.edu")).thenReturn(Optional.empty());

        BroadcastRequest request = new BroadcastRequest();
        request.setMessage("Should not be sent");

        assertThatThrownBy(() -> adminService.broadcastAlert("ghost@campus.edu", request))
                .isInstanceOf(IllegalArgumentException.class);

        verify(notificationService, never()).broadcastToAll(any(), any());
    }

    @Test
    void banUser_disablesUserAndWritesAuditLog() {
        when(userRepository.findByEmail("admin@campus.edu")).thenReturn(Optional.of(admin));
        when(userRepository.findById(targetUser.getId())).thenReturn(Optional.of(targetUser));

        adminService.banUser("admin@campus.edu", targetUser.getId());

        assertThat(targetUser.isEnabled()).isFalse();
        verify(userRepository).save(targetUser);
        verify(auditLogRepository).save(argThat((AuditLog log) ->
                log.getAction().equals("BAN_USER") && log.getTargetId().equals(targetUser.getId())));
    }

    @Test
    void banUser_unknownAdmin_throws() {
        when(userRepository.findByEmail("ghost@campus.edu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.banUser("ghost@campus.edu", targetUser.getId()))
                .isInstanceOf(IllegalArgumentException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void deletePost_removesPostAndWritesAuditLog() {
        UUID postId = UUID.randomUUID();
        when(userRepository.findByEmail("admin@campus.edu")).thenReturn(Optional.of(admin));

        adminService.deletePost("admin@campus.edu", postId);

        verify(postRepository).deleteById(postId);
        verify(auditLogRepository).save(argThat((AuditLog log) ->
                log.getAction().equals("DELETE_POST") && log.getTargetId().equals(postId)));
    }

    @Test
    void fileReport_linksTargetPostWhenProvided() {
        UUID postId = UUID.randomUUID();
        when(userRepository.findByEmail("bad@campus.edu")).thenReturn(Optional.of(targetUser));
        when(postRepository.findById(postId)).thenReturn(Optional.empty());

        CreateReportRequest request = new CreateReportRequest();
        request.setTargetPostId(postId);
        request.setReason("Spam content");

        ReportResponse response = adminService.fileReport("bad@campus.edu", request);

        assertThat(response.getReason()).isEqualTo("Spam content");
        assertThat(response.getStatus()).isEqualTo("OPEN");
        verify(reportRepository).save(any());
    }

    @Test
    void resolveReport_updatesStatusAndWritesAuditLog() {
        UUID reportId = UUID.randomUUID();
        com.campusconnect.model.Report report = com.campusconnect.model.Report.builder()
                .id(reportId).reporter(targetUser).reason("Spam").status("OPEN").build();

        when(userRepository.findByEmail("admin@campus.edu")).thenReturn(Optional.of(admin));
        when(reportRepository.findById(reportId)).thenReturn(Optional.of(report));

        adminService.resolveReport("admin@campus.edu", reportId, "RESOLVED");

        assertThat(report.getStatus()).isEqualTo("RESOLVED");
        verify(reportRepository).save(report);
        verify(auditLogRepository).save(argThat((AuditLog log) -> log.getAction().equals("RESOLVE_REPORT_RESOLVED")));
    }
}
