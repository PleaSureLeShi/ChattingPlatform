package com.selina.chatplatform.dto;

import com.selina.chatplatform.entity.Room.RoomStatus;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AllRoomResponseDTO {

    private final Long id; // 房间 ID
    private final String roomName; // 房间名称
    private final String createdAt; // 创建时间
    private final RoomStatus roomStatus; // 房间状态
    private final boolean isBanned; // 封禁状态

    // 构造函数
    public AllRoomResponseDTO(Long id, String roomName, String createdAt, RoomStatus roomStatus, boolean isBanned) {
        this.id = id;
        this.roomName = roomName;
        this.createdAt = createdAt;
        this.roomStatus = roomStatus;
        this.isBanned = isBanned;
    }

}