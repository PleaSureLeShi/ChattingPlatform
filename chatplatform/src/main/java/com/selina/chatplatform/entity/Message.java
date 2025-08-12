package com.selina.chatplatform.entity;

import com.selina.chatplatform.converter.MessageStatusConverter;
import com.selina.chatplatform.converter.MessageTypeConverter;
import com.selina.chatplatform.enums.MessageStatus;
import com.selina.chatplatform.enums.MessageType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Convert(converter = MessageTypeConverter.class)
    @Column(name = "message_type", nullable = false)
    private MessageType type;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "sent_time", nullable = false)
    private LocalDateTime sendTime = LocalDateTime.now();

    @Convert(converter = MessageStatusConverter.class)
    @Column(name = "status", nullable = false)
    private MessageStatus status = MessageStatus.ACTIVE;

    @Column(name = "file_size")
    private Long size; // 文件大小，单位：字节

}

