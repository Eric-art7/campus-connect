package com.campusconnect.repository;

import com.campusconnect.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByChatRoom_IdOrderBySentAtAsc(UUID chatRoomId);
}
