package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AdminResponse {
    private Long id;
    private String username;
    private String nickname;
    private Integer role;

    public AdminResponse(Long id, String username, String nickname, Integer role) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.role = role;
    }

}