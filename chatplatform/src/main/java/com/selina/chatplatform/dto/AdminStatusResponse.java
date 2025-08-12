package com.selina.chatplatform.dto;

import lombok.Getter;

// 响应数据对象
@Getter
public class AdminStatusResponse {
    private final String message;

    public AdminStatusResponse(String message) {
        this.message = message;
    }

}