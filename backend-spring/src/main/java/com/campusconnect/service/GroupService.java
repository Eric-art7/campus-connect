package com.campusconnect.service;

import com.campusconnect.dto.CreateGroupRequest;
import com.campusconnect.dto.GroupResponse;
import com.campusconnect.model.*;
import com.campusconnect.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    public GroupResponse createGroup(String ownerEmail, CreateGroupRequest request) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        StudyGroup group = StudyGroup.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();
        groupRepository.save(group);

        groupMemberRepository.save(GroupMember.builder().group(group).user(owner).role("ADMIN").build());

        ChatRoom chatRoom = ChatRoom.builder().isGroup(true).group(group).build();
        chatRoomRepository.save(chatRoom);

        return toResponse(group);
    }

    public void joinGroup(String userEmail, UUID groupId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        StudyGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        if (!groupMemberRepository.existsByGroup_IdAndUser_Id(groupId, user.getId())) {
            groupMemberRepository.save(GroupMember.builder().group(group).user(user).role("MEMBER").build());
        }
    }

    public List<GroupResponse> listAll() {
        return groupRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public UUID getChatRoomId(UUID groupId) {
        return chatRoomRepository.findByGroup_Id(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Chat room not found for group"))
                .getId();
    }

    public List<GroupResponse> listMine(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return groupMemberRepository.findByUser_Id(user.getId()).stream()
                .map(gm -> toResponse(gm.getGroup()))
                .collect(Collectors.toList());
    }

    private GroupResponse toResponse(StudyGroup group) {
        long memberCount = groupMemberRepository.findByGroup_Id(group.getId()).size();
        return new GroupResponse(group.getId(), group.getName(), group.getDescription(),
                group.getOwner().getId(), memberCount, group.getCreatedAt());
    }
}
