package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserMyInfoResponse {
    private Long id;            // 用户ID
    private String username;    // 用户名
    private String nickname;    // 昵称
    private String phone;       // 手机号
    private String email;       // 邮箱
    private String avatar;      // 头像的 URL
    private String bio;         // 个人简介
    private String tags;        // 标签 (JSON字符串)
    private Integer friendCount; // 好友数量
    private Integer roomCount;   // 加入房间数量
    private Integer role;        // 用户角色
    private Integer status;      // 用户状态
    private Boolean isOnline;    // 在线状态
}
