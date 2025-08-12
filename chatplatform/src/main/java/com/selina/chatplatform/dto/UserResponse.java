package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

// 用户响应类
@Setter
@Getter
public class UserResponse {
    private Long id;
    private String avatar;
    private String username;
    private String nickname;
    private Integer role;

    public UserResponse(Long id, byte[] avatar, String username, String nickname, Integer role) {
        this.id = id;
        this.avatar = avatar != null ? "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(avatar) : null; // 转换为 Base64
        this.username = username;
        this.nickname = nickname;
        this.role = role;
    }

}