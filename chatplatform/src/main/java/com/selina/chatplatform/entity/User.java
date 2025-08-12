package com.selina.chatplatform.entity;

import com.selina.chatplatform.enums.Gender;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 用户唯一标识

    @Column(unique = true, nullable = false, length = 50)
    private String username; // 用户名

    @Column(nullable = false, length = 50)
    private String nickname; // 昵称


    @Column(nullable = false)
    private String password; // 密码（存储哈希值）

    @Column(unique = true, length = 20)
    private String phone; // 手机号

    @Column(unique = true, length = 100)
    private String email; // 邮箱

    @Lob
    private byte[] avatar; // 用户头像，存储为二进制格式

    @Enumerated(EnumType.STRING)
    private Gender gender; // 性别（使用枚举类型）

    @Column(columnDefinition = "TEXT")
    private String bio; // 个性签名 / 个人简介

    @Column(columnDefinition = "TEXT")
    private String tags; // 用户标签（存储为 JSON 格式）

    @Column(name = "role_id") // 映射到数据库中的 role_id 列
    private Integer role;// 角色 ID，1=站长，2=管理员，3=用户roleid

    @Column(nullable = false)
    private Integer status = 1; // 用户状态，1=正常，0=封禁

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false, updatable = false)
    private Date createdAt; // 注册时间

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date updatedAt; // 更新时间

    @Column(nullable = false)
    private Boolean isOnline = false; // 在线状态，1=在线，0=离线

    @Column(nullable = false)
    private Integer failedAttempts = 0; // 登录失败次数

    @Temporal(TemporalType.TIMESTAMP)
    private Date lastLoginAt; // 最后登录时间

}


