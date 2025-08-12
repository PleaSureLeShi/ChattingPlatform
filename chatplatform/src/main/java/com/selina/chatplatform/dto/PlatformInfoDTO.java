package com.selina.chatplatform.dto;

import lombok.Data;

@Data
public class PlatformInfoDTO {
    private Long userCount;      // 当前用户总数
    private Long activeUsers;    // 近七天活跃用户数
    private Long roomCount;      // 当前房间总数
}