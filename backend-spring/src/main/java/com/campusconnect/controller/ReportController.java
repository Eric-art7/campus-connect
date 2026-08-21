package com.campusconnect.controller;

import com.campusconnect.dto.CreateReportRequest;
import com.campusconnect.dto.ReportResponse;
import com.campusconnect.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// Any authenticated user can file a report; only admins can resolve them (see AdminController).
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final AdminService adminService;

    @PostMapping
    public ResponseEntity<ReportResponse> file(Authentication auth, @Valid @RequestBody CreateReportRequest request) {
        return ResponseEntity.ok(adminService.fileReport(auth.getName(), request));
    }
}
