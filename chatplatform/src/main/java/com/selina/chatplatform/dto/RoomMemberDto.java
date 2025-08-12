package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoomMemberDto {
    private String id;        // 用户ID
    private String nickname;  // 用户昵称
    private String avatar;    // 用户头像
}