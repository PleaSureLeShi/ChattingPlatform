package com.selina.chatplatform.dto;

import lombok.Getter;

@Getter
public class BanResponse {
    private final String message;

    public BanResponse(String message) {
        this.message = message;
    }
}