package com.selina.chatplatform.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetRoomsDto{

    private Long id;                 // 房间ID
    private String name;            // 房间名称
    private String owner;           // 房间拥有者
    private Integer userCount;      // 当前用户数
}