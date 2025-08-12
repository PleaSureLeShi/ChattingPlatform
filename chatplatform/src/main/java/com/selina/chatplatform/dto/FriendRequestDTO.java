package com.selina.chatplatform.dto;

import lombok.Data;

@Data
public class FriendRequestDTO {
    private String id;
    private String requesterId;
    private String nickname;
}