package com.selina.chatplatform.service;

import com.selina.chatplatform.entity.Message;
import com.selina.chatplatform.enums.MessageStatus;
import com.selina.chatplatform.enums.MessageType;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Slf4j
@Component
@ServerEndpoint("/ws/rooms/{roomId}/users/{userId}")
public class WebSocketServer {
    private static ApplicationContext applicationContext;

    @Autowired
    public void setApplicationContext(ApplicationContext applicationContext) {
        WebSocketServer.applicationContext = applicationContext;
    }

    private static UserService getUserService() {
        return applicationContext.getBean(UserService.class);
    }

    private static RoomService getRoomService() {
        return applicationContext.getBean(RoomService.class);
    }

    private static MessageService getMessageService() {
        return applicationContext.getBean(MessageService.class);
    }

    private ObjectMapper getObjectMapper() {
        return applicationContext.getBean(ObjectMapper.class);
    }

    private static final ConcurrentHashMap<Long, ConcurrentHashMap<Long, Session>> onlineUsers = new ConcurrentHashMap<>();

    @OnClose
    public void onClose(Session session, @PathParam("userId") Long userId, @PathParam("roomId") Long roomId) {
        log.info("用户 {} 从 WebSocket 断开连接", userId);
        ConcurrentHashMap<Long, Session> roomSessions = onlineUsers.get(roomId);
        if (roomSessions != null) {
            roomSessions.remove(userId);
            if (roomSessions.isEmpty()) {
                onlineUsers.remove(roomId);
            }
        }
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("roomId") Long roomId, @PathParam("userId") Long userId) {
        try {
            UserService userService = getUserService();
            RoomService roomService = getRoomService();

            // 验证用户是否存在
            if (!userService.existsById(userId)) {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "用户不存在"));
                return;
            }

            // 验证房间是否存在
            if (!roomService.existsById(roomId)) {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "房间不存在"));
                return;
            }

            // 验证用户是否在房间中
            if (!roomService.UserInRoom(userId, roomId)) {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "用户未加入房间"));
                return;
            }
            // 存储会话到房间
            ConcurrentHashMap<Long, Session> roomSessions = onlineUsers.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>());
            if (roomSessions.containsKey(userId)) {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "重复连接"));
                return;
            }
            roomSessions.put(userId, session);
            log.info("用户 {} 成功连接房间 {}", userId, roomId);

        } catch (IOException e) {
            log.error("连接异常: {}", e.getMessage());
        }
    }

    @OnMessage
    public void onMessage(String message,
                          Session session,
                          @PathParam("roomId") Long roomId,
                          @PathParam("userId") Long userId) {
        try {
            // 检查用户是否在房间中
            if (!getRoomService().UserInRoom(userId, roomId)) {  // 使用实例化的服务
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "用户已离开房间"));
                return;
            }

            Map<String, Object> jsonMap;
            try {
                jsonMap = getObjectMapper().readValue(message, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("解析消息失败: {}", e.getMessage());
                log.error("原始消息内容: {}", message); // 这里输出原始消息内容，以供调试
                return;
            }

            log.info("接收到的消息: {}", jsonMap);
            // 处理撤回消息
            if ("RECALL".equals(jsonMap.get("type"))) {
                handleRecallMessage(jsonMap, userId);
                log.info("接收到撤回的消息: {}", jsonMap);
                return;
            }

            // 构建消息实体
            Message msgEntity = new Message();
            msgEntity.setRoomId(Long.parseLong(jsonMap.get("roomId").toString()));
            msgEntity.setUserId(userId);
            msgEntity.setType(MessageType.fromValue(jsonMap.get("messageType").toString().toLowerCase()));
            msgEntity.setContent(jsonMap.get("content").toString());
            msgEntity.setSize(jsonMap.containsKey("fileSize") ? Long.parseLong(jsonMap.get("fileSize").toString()) : 0L);
            msgEntity.setStatus(MessageStatus.fromValue(jsonMap.get("status").toString().toLowerCase()));
            Message savedMessage = getMessageService().saveAndRetrieveId(msgEntity);

            // 广播消息
            Map<String, Object> broadcastMsg = Map.of(
                    "type", "MESSAGE",
                    "messageId", savedMessage.getId(),
                    "roomId", savedMessage.getRoomId(),
                    "content", savedMessage.getContent(),
                    "senderId", userId,
                    "timestamp", LocalDateTime.now().toString()
            );
            String broadcastJson = getObjectMapper().writeValueAsString(broadcastMsg);

            // 广播消息
            ConcurrentHashMap<Long, Session> roomSessions = onlineUsers.get(roomId);
            if (roomSessions != null) {
                roomSessions.values().forEach(userSession -> {
                    try {
                        userSession.getAsyncRemote().sendText(broadcastJson);
                    } catch (Exception e) {
                        log.error("向用户发送消息失败: {}", e.getMessage());
                    }
                });
            }

        } catch (Exception e) {
            log.error("消息处理失败: {}", e.getMessage());
        }
    }

    private void handleRecallMessage(Map<String, Object> jsonMap, Long userId) {
        Long messageId = Long.valueOf(jsonMap.get("messageId").toString());

        //
        log.info("尝试撤回消息ID: {}", messageId);
        getMessageService().recallMessage(messageId, userId);
    }

    public static void broadcastToRoom(Long roomId, Map<String, Object> message) {
        ConcurrentHashMap<Long, Session> roomSessions = onlineUsers.get(roomId);
        if (roomSessions != null) {
            try {
                String broadcastJson = new ObjectMapper().writeValueAsString(message); // 将消息转为 JSON
                roomSessions.values().forEach(userSession -> {
                    try {
                        userSession.getAsyncRemote().sendText(broadcastJson); // 广播消息
                    } catch (Exception e) {
                        log.error("向用户发送消息失败: {}", e.getMessage());
                    }
                });
            } catch (IOException e) {
                log.error("消息失败: {}", e.getMessage());
            }
        }
    }
}