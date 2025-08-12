package com.selina.chatplatform.service;

import com.selina.chatplatform.entity.Message;
import com.selina.chatplatform.enums.MessageStatus;
import com.selina.chatplatform.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatWebSocketHandler {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageRepository messageRepository;

    @MessageMapping("/sendMessage")
    public void sendMessage(Message message) {
        // 设置时间和状态
        message.setSendTime(LocalDateTime.now());
        message.setStatus(MessageStatus.ACTIVE);

        // 保存到数据库
        messageRepository.save(message);

        // 广播消息到所有订阅的客户端
        messagingTemplate.convertAndSend("/topic/messages", message);
    }

}