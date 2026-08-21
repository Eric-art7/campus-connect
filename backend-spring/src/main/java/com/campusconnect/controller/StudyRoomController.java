package com.campusconnect.controller;

import com.campusconnect.dto.CreateStudyRoomRequest;
import com.campusconnect.dto.SharedNoteRequest;
import com.campusconnect.dto.StudyRoomResponse;
import com.campusconnect.service.StudyRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/study-rooms")
@RequiredArgsConstructor
public class StudyRoomController {

    private final StudyRoomService studyRoomService;

    @PostMapping
    public ResponseEntity<StudyRoomResponse> create(Authentication auth, @Valid @RequestBody CreateStudyRoomRequest request) {
        return ResponseEntity.ok(studyRoomService.createRoom(auth.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<StudyRoomResponse>> listAll() {
        return ResponseEntity.ok(studyRoomService.listAll());
    }

    @GetMapping("/{roomId}/notes")
    public ResponseEntity<Map<String, String>> getNotes(@PathVariable UUID roomId) {
        return ResponseEntity.ok(Map.of("content", studyRoomService.getOrUpdateNotes(roomId, null)));
    }

    @PutMapping("/{roomId}/notes")
    public ResponseEntity<Map<String, String>> updateNotes(@PathVariable UUID roomId, @RequestBody SharedNoteRequest request) {
        return ResponseEntity.ok(Map.of("content", studyRoomService.getOrUpdateNotes(roomId, request.getContent())));
    }
}
