package com.selina.chatplatform.service;

import com.selina.chatplatform.entity.FriendMessage;
import com.selina.chatplatform.repository.FriendMessageRepository; // 你的 FriendMessageRepository
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FriendMessageService {

    private final FriendMessageRepository friendMessageRepository; // 引用消息存储的 Repository

    @Autowired
    public FriendMessageService(FriendMessageRepository friendMessageRepository) {
        this.friendMessageRepository = friendMessageRepository;
    }

    public void save(FriendMessage message) {
        friendMessageRepository.save(message); // 保存消息到数据库
    }

    public List<FriendMessage> getUnreadMessages(Long userId) {
        return friendMessageRepository.findByToAndIsReadFalse(userId);
    }
    public Page<FriendMessage> getChatHistory(Long user1, Long user2, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return friendMessageRepository.findChatHistory(user1, user2, pageable);
    }
    @Transactional
    public void markMessagesAsRead(Long userId) {
        friendMessageRepository.markMessagesAsRead(userId);
    }

}