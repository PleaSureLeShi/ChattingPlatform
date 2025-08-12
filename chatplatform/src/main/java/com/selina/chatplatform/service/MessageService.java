package com.selina.chatplatform.service;

import com.selina.chatplatform.entity.Message;
import com.selina.chatplatform.enums.MessageStatus;
import com.selina.chatplatform.repository.MessageRepository;
import jakarta.transaction.Transactional;
import jakarta.websocket.Session;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Async("messageTaskExecutor")
    @Transactional
    public Message saveMessage(Message message) {
        return messageRepository.save(message); // 同步保存
    }
    public void asyncSaveMessage(Message message) {
        messageRepository.save(message);
    }
    public void asyncSaveAndBroadcast(Message message) {
        // 确保ID生成
        Message savedMessage = messageRepository.save(message);

        // 读取+广播消息
        Map<String, Object> broadcastMsg = Map.of(
                "type", "MESSAGE",
                "messageId", savedMessage.getId(),
                "roomId", savedMessage.getRoomId(),
                "content", savedMessage.getContent(),
                "senderId", savedMessage.getUserId(),
                "timestamp", LocalDateTime.now().toString()
        );

        messagingTemplate.convertAndSend("/topic/room/" + savedMessage.getRoomId(), broadcastMsg);
    }
    @Transactional
    public Message saveAndRetrieveId(Message message) {
        return messageRepository.save(message);
    }
    @Transactional
    public void recallMessage(Long messageId, Long userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息不存在"));

        if (!message.getUserId().equals(userId)) {
            throw new RuntimeException("无权撤回该消息");
        }

        message.setStatus(MessageStatus.DELETED);
        String originalContent = message.getContent();
        message.setContent("该消息已被撤回");
        messageRepository.save(message);

        // 发送撤回通知
        Map<String, Object> recallMsg = Map.of(
                "type", "RECALL",
                "messageId", messageId,
                "roomId", message.getRoomId(),
                "originalContent", originalContent,
                "messageType", message.getType().getValue()
        );
        log.info("准备发送撤回通知: {}", recallMsg); // 添加日志

        WebSocketServer.broadcastToRoom(message.getRoomId(), recallMsg);
    }}
