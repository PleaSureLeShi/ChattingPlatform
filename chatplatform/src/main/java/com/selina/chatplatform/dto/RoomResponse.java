package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomResponse {
    private boolean success;     // 是否创建成功
    private Long roomId;         // 创建的房间ID
    private String message;      // 相关消息

    public RoomResponse(boolean success, Long roomId, String message) {
        this.success = success;
        this.roomId = roomId;
        this.message = message;
    }
}