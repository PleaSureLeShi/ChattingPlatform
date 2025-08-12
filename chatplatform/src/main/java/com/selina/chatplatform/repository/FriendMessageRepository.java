package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.FriendMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FriendMessageRepository extends JpaRepository<FriendMessage, Long> {
    List<FriendMessage> findByFromAndTo(Long from, Long to);


    List<FriendMessage> findByToAndIsReadFalse(Long to);

    @Modifying
    @Query("UPDATE FriendMessage m SET m.isRead = true WHERE m.to = :userId AND m.isRead = false")
    void markMessagesAsRead(@Param("userId") Long userId);

    @Query("SELECT m FROM FriendMessage m WHERE (m.from = :user1 AND m.to = :user2) OR (m.from = :user2 AND m.to = :user1) ORDER BY m.timestamp DESC")
    Page<FriendMessage> findChatHistory(
            @Param("user1") Long user1,
            @Param("user2") Long user2,
            Pageable pageable);
}