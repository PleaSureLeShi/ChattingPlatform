package com.selina.chatplatform.entity;

import com.selina.chatplatform.converter.FriendshipStatusConverter;
import com.selina.chatplatform.enums.FriendshipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@Entity
@Table(name = "friendships")
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 唯一标识

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user"))
    private User user; // 用户ID

    @ManyToOne(optional = false)
    @JoinColumn(name = "friend_id", nullable = false, foreignKey = @ForeignKey(name = "fk_friend"))
    private User friend; // 好友用户ID

    @Convert(converter = FriendshipStatusConverter.class)
    @Column(nullable = false)
    private FriendshipStatus status;


    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt; // 创建时间

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt; // 状态更新时间

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "cooldown_end")
    private Date cooldownEnd; // 冷却期结束时间

    @Column(name = "is_deleted", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean isDeleted = false; // 是否已被逻辑删除

    @Column(name = "remark", length = 255)
    private String remark; // 好友备注（用户自定义备注）


}



