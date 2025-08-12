package com.selina.chatplatform.dto;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginRequestDto {
    private String account;

    private String password;

    private boolean remember;

}