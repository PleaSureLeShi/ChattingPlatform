package com.selina.chatplatform.entity;

import com.selina.chatplatform.converter.RoomStatusConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 房间唯一标识

    @Column(name = "room_name", unique = true, nullable = false, length = 100)
    private String roomName; // 房间名称，要求唯一

    @Column(name = "room_passwd")
    private String roomPassword; // 房间密码（加密存储）

    @Column(name = "room_desc", columnDefinition = "TEXT")
    private String roomDescription; // 房间描述

    @Column(name = "room_type", nullable = false)
    private String roomType; // 房间类型

    @Convert(converter = RoomStatusConverter.class)
    @Column(name = "room_status", nullable = false)
    private RoomStatus roomStatus; // 房间状态


    @Column(name = "max_members", nullable = false)
    private Integer maxMembers; // 最大人数

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_owner"))
    private User owner; // 房主用户 ID

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt; // 房间创建时间

    // 房间状态枚举

    @Getter
    public enum RoomStatus {
        PUBLIC("public"),
        PRIVATE("private"),
        ENCRYPTED("encrypted"),
        ARCHIVED("archived"),
        SUSPENDED("suspended");


        private final String value;

        RoomStatus(String value) {
            this.value = value;
        }


        public static RoomStatus fromValue(String value) {
            for (RoomStatus status : RoomStatus.values()) {
                if (status.getValue().equals(value)) {
                    return status; // 比较时不需要大小写转换
                }
            }
            throw new IllegalArgumentException("无效的房间状态: " + value);
        }

    }
}

