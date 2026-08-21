package com.campusconnect.controller;

import com.campusconnect.dto.CreateGroupRequest;
import com.campusconnect.dto.GroupResponse;
import com.campusconnect.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    public ResponseEntity<GroupResponse> create(Authentication auth, @Valid @RequestBody CreateGroupRequest request) {
        return ResponseEntity.ok(groupService.createGroup(auth.getName(), request));
    }

    @PostMapping("/{groupId}/join")
    public ResponseEntity<Void> join(Authentication auth, @PathVariable UUID groupId) {
        groupService.joinGroup(auth.getName(), groupId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<GroupResponse>> listAll() {
        return ResponseEntity.ok(groupService.listAll());
    }

    @GetMapping("/mine")
    public ResponseEntity<List<GroupResponse>> listMine(Authentication auth) {
        return ResponseEntity.ok(groupService.listMine(auth.getName()));
    }

    @GetMapping("/{groupId}/chat-room")
    public ResponseEntity<java.util.Map<String, UUID>> chatRoom(@PathVariable UUID groupId) {
        return ResponseEntity.ok(java.util.Map.of("chatRoomId", groupService.getChatRoomId(groupId)));
    }
}
