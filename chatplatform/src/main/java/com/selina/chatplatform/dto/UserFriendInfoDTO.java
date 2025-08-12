package com.selina.chatplatform.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserFriendInfoDTO
{
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private Integer friendCount;
    private Integer roomCount;
    private Integer role;
    private Integer status;
    private Boolean isOnline;
}