package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;

@Setter
@Getter
public class LoginResponse {
    private boolean success; // 登录是否成功
    private String message;  // 反馈消息
    private String token;    // JWT 或会话 token
    private Long id;         // 用户 ID
    private String role;     // 用户角色
    private String username; // 用户名
    private String nickname; // 用户昵称
    private String avatar;    // 用户头像

    // 构造函数
    public LoginResponse(boolean success, String message, String token, Long id, String role, String username, String nickname, byte[] avatar) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.id = id;
        this.role = role;
        this.username = username;
        this.nickname = nickname;
        this.avatar = Arrays.toString(avatar);
    }
}