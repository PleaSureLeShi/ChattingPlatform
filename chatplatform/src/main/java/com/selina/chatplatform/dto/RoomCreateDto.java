package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomCreateDto {
    private String room_name;    // 房间名称
    private String room_desc;    // 房间描述
    private String room_type;    // 房间类型 (如：game, study等)
    private String room_status;   // 房间状态 (public, private等)
    private Integer max_members;  // 最大成员数
    private Long owner_id;        // 房主ID
}