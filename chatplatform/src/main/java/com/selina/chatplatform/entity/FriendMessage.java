package com.selina.chatplatform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "friendmessage") // 数据库表名
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FriendMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 自增
    @Column(name = "id")
    private Long id; // 消息 ID

    @Column(name = "sender", nullable = false)
    private Long from; // 发送者 ID

    @Column(name = "receiver", nullable = false)
    private Long to; // 接收者 ID

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content; // 消息内容

    @Column(name = "timestamp", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp; // 发送时间

    @Column(name = "is_read", nullable = false)
    private boolean isRead; // 消息是否已读
}