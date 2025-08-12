package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserInfoResponse {
    private Long id;            // 用户ID
    private String username;    // 用户名
    private String nickname;    // 昵称
    private String avatar;      // 头像的 URL
    private Integer friendCount; // 好友数
    private Integer roomCount;    // 房间数
    private Integer role;       // 角色ID
    private Integer status;     // 状态
    private Boolean isOnline;   // 是否在线 (true=在线, false=离线)
}