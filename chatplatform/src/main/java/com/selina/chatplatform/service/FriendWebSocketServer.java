package com.selina.chatplatform.service;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.selina.chatplatform.config.CustomSpringConfigurator;
import com.selina.chatplatform.dto.HeartbeatMessage;
import com.selina.chatplatform.entity.FriendMessage;
import com.selina.chatplatform.entity.MessageEntity;
import com.selina.chatplatform.utils.RedisUtil;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

@Component
@ServerEndpoint(
        value = "/ws/single/{userId}",
decoders = { MessageEntityDecode.class, HeartbeatMessageDecode.class }, // 添加心跳包解码器
encoders = { MessageEntityEncode.class, HeartbeatMessageEncode.class }, // 添加心跳包编码器
configurator = CustomSpringConfigurator.class

)
public class FriendWebSocketServer {

    private Session session;
    private Gson gson;
    private RedisUtil redis;
    private FriendMessageService messageService;





    // 存储所有的用户连接
    private static final Map<Long, Session> SINGLE_CHAT_WEBSOCKET_MAP = new ConcurrentHashMap<>();
    @Autowired
    public void initDependencies(Gson gson, RedisUtil redis, FriendMessageService messageService) {
        this.gson = gson;
        this.redis = redis;
        this.messageService = messageService;
    }



    @OnOpen
    public void onOpen(@PathParam("userId") Long userId, Session session) {
        this.session = session;
        // 设置会话超时时间为 30 分钟（单位：毫秒）
        session.setMaxIdleTimeout(1800000);
        SINGLE_CHAT_WEBSOCKET_MAP.put(userId, session);

        // 获取未读消息
        List<FriendMessage> unread = messageService.getUnreadMessages(userId);
        if (unread != null && !unread.isEmpty()) {
            // 限制每次发送的消息数量，避免积压
            int batchSize = 10; // 每次发送 10 条消息
            for (int i = 0; i < unread.size(); i += batchSize) {
                List<FriendMessage> batch = unread.subList(i, Math.min(i + batchSize, unread.size()));
                for (FriendMessage msg : batch) {
                    session.getAsyncRemote().sendText(gson.toJson(msg));
                }
                try {
                    Thread.sleep(100); // 每批消息之间间隔 100 毫秒
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @OnMessage
    public void onMessage(String message) throws IOException {
        System.out.println("收到消息: " + message); // 打印原始消息
        try {
            // 解析和处理消息
        } catch (JsonSyntaxException e) {
            System.err.println("JSON 解析失败: " + e.getMessage());
        }
        try {
            // 尝试解析为心跳包
            HeartbeatMessage heartbeatMessage = gson.fromJson(message, HeartbeatMessage.class);
            if (heartbeatMessage != null && "ping".equals(heartbeatMessage.getType())) {
                System.out.println("收到心跳包: ping");
                // 回复 Pong
                HeartbeatMessage pongMessage = new HeartbeatMessage();
                pongMessage.setType("pong");
                session.getAsyncRemote().sendText(gson.toJson(pongMessage));
                System.out.println("发送心跳包响应: pong");
                return;
            }

            // 如果不是心跳包，尝试解析为普通消息
            MessageEntity messageEntity = gson.fromJson(message, MessageEntity.class);
            if (messageEntity.getMessage() == null || messageEntity.getMessage().trim().isEmpty()) {
                System.out.println("无效消息，内容为空，不处理此消息");
                return;
            }

            // 处理普通消息
            FriendMessage msg = new FriendMessage();
            msg.setFrom(messageEntity.getFrom());
            msg.setTo(messageEntity.getTo());
            msg.setContent(messageEntity.getMessage());
            msg.setTimestamp(new Date());
            msg.setRead(false); // 初始状态为未读

            messageService.save(msg);

            // 存储到 Redis
            String key = LongStream.of(messageEntity.getFrom(), messageEntity.getTo())
                    .sorted()
                    .mapToObj(String::valueOf)
                    .collect(Collectors.joining("-"));
            redis.set(key, messageEntity);

            // 如果用户在线就将信息发送给指定用户
            Session targetSession = SINGLE_CHAT_WEBSOCKET_MAP.get(messageEntity.getTo());
            if (targetSession != null) {
                targetSession.getBasicRemote().sendText(gson.toJson(messageEntity));
            }
        } catch (JsonSyntaxException e) {
            System.err.println("JSON 解析失败: " + e.getMessage());
            // 发送错误响应给客户端
            session.getAsyncRemote().sendText("{\"error\": \"Invalid message format\"}");
        }
    }


    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        // 用户退出时，从 map 中删除信息
        SINGLE_CHAT_WEBSOCKET_MAP.remove(userId);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
        // 发送错误信息给客户端
        if (session.isOpen()) {
            session.getAsyncRemote().sendText("{\"error\": \"" + error.getMessage() + "\"}");
        }
        // 只有在会话无法恢复时才关闭
        if (error instanceof IOException && !session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}

