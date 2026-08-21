package com.campusconnect.repository;

import com.campusconnect.model.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GroupMemberRepository extends JpaRepository<GroupMember, GroupMember.GroupMemberId> {
    List<GroupMember> findByGroup_Id(UUID groupId);
    List<GroupMember> findByUser_Id(UUID userId);
    boolean existsByGroup_IdAndUser_Id(UUID groupId, UUID userId);
}
