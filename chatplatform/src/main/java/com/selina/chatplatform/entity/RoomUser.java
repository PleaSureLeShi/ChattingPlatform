package com.selina.chatplatform.entity;

import com.selina.chatplatform.converter.UserStatusConverter;
import com.selina.chatplatform.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Entity
@Table(name = "room_users")
public class RoomUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 唯一标识

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room"))
    private Room room; // 房间ID

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user"))
    private User user; // 用户ID

    @Column(name = "is_owner", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean isOwner = false; // 是否为房主

    @Column(name = "is_muted", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean isMuted = false; // 是否被禁言

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "mute_until")
    private Date muteUntil; // 禁言到期时间

    @Convert(converter = UserStatusConverter.class) // 使用自定义转换器
    @Column(name = "status")
    private UserStatus status ;


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "joined_at", nullable = false, updatable = false)
    private Date joinedAt; // 加入时间

}

