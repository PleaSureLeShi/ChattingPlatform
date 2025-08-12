package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegisterRequest {
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String password;
    private boolean agreement;
}