package com.selina.chatplatform.controller;

import com.selina.chatplatform.entity.Message;
import com.selina.chatplatform.enums.MessageStatus;
import com.selina.chatplatform.enums.MessageType;
import com.selina.chatplatform.repository.MessageRepository;
import com.selina.chatplatform.service.MessageService;
import com.selina.chatplatform.service.WebSocketServer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private final MessageService messageService;
    private final WebSocketServer webSocketServer;  // 注入 WebSocketServer

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long roomId,
            @RequestParam Long userId) throws IOException {

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, fileName);
        Files.createDirectories(filePath.getParent());
        file.transferTo(filePath);

        Message message = new Message();
        message.setRoomId(roomId);
        message.setUserId(userId);
        message.setType(getMessageType(Objects.requireNonNull(file.getContentType())));
        message.setContent(filePath.toString());
        message.setSize(file.getSize());
        message.setStatus(MessageStatus.ACTIVE); // 显式设置状态

        // 保存消息并获取已保存的消息ID
        Message savedMessage = messageService.saveAndRetrieveId(message);

        // 构建广播消息
        Map<String, Object> broadcastMsg = Map.of(
                "type", "FILE",
                "messageId", savedMessage.getId(),
                "roomId", savedMessage.getRoomId(),
                "content", savedMessage.getContent(),
                "senderId", userId,
                "timestamp", LocalDateTime.now().toString()
        );

        // 调用 WebSocketServer 广播消息
        webSocketServer.broadcastToRoom(roomId, broadcastMsg);  // 自定义广播方法

        return ResponseEntity.ok(Map.of(
                "fileUrl", "/uploads/" + fileName,
                "messageId", savedMessage.getId().toString()
        ));
    }

    private MessageType getMessageType(String contentType) {
        if (contentType.startsWith("image/")) {
            return MessageType.IMAGE;
        } else if (contentType.startsWith("application/")) {
            return MessageType.FILE;
        }
        return MessageType.OTHER;
    }
}