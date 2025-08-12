package com.selina.chatplatform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageEntity {

    private Long from;      // 发送者 ID
    private Long to;        // 接收者 ID
    private String message; // 消息内容
    private Date time;      // 发送时间
    private boolean isRead; // 是否已读


}
