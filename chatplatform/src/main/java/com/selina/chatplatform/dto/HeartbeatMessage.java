package com.selina.chatplatform.dto;

import lombok.Getter;

@Getter
public class HeartbeatMessage {
    private String type;

    public void setType(String type) {
        this.type = type;
    }
}