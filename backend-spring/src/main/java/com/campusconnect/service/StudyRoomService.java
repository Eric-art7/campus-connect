package com.campusconnect.service;

import com.campusconnect.dto.*;
import com.campusconnect.model.*;
import com.campusconnect.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyRoomService {

    private final StudyRoomRepository studyRoomRepository;
    private final GroupRepository groupRepository;
    private final SharedNoteRepository sharedNoteRepository;
    private final UserRepository userRepository;

    public StudyRoomResponse createRoom(String creatorEmail, CreateStudyRoomRequest request) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        StudyGroup group = null;
        if (request.getGroupId() != null) {
            group = groupRepository.findById(request.getGroupId())
                    .orElseThrow(() -> new IllegalArgumentException("Group not found"));
        }

        StudyRoom room = StudyRoom.builder()
                .group(group)
                .title(request.getTitle())
                .scheduledAt(request.getScheduledAt())
                .createdBy(creator)
                .build();
        studyRoomRepository.save(room);

        sharedNoteRepository.save(SharedNote.builder().studyRoom(room).content("").build());

        return toResponse(room);
    }

    public List<StudyRoomResponse> listAll() {
        return studyRoomRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public String getOrUpdateNotes(UUID roomId, String newContent) {
        SharedNote note = sharedNoteRepository.findByStudyRoom_Id(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Study room not found"));
        if (newContent != null) {
            note.setContent(newContent);
            sharedNoteRepository.save(note);
        }
        return note.getContent();
    }

    // Deterministic Jitsi room name: UR-CampusConnect-{studyRoomId}
    private String jitsiRoomName(UUID studyRoomId) {
        return "UR-CampusConnect-" + studyRoomId;
    }

    private StudyRoomResponse toResponse(StudyRoom room) {
        return new StudyRoomResponse(
                room.getId(),
                room.getGroup() != null ? room.getGroup().getId() : null,
                room.getTitle(),
                room.getScheduledAt(),
                jitsiRoomName(room.getId())
        );
    }
}
