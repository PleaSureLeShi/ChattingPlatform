package com.selina.chatplatform.dto;

import lombok.Getter;

// register返回消息
@Getter
public class RegisterResponse {
    private final boolean success;
    private final String message;

    public RegisterResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }


}
