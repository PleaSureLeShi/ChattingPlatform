package com.selina.chatplatform.enums;

import lombok.Getter;

// 用户状态枚举
@Getter
public enum UserStatus {
    ACTIVE("active"),
    MUTED("muted"),
    BANNED("banned"),
    LEFT("left");

    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public static UserStatus fromValue(String value) {
        for (UserStatus status : UserStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) { // 忽略大小写比较
                return status;
            }
        }
        throw new IllegalArgumentException("无效的用户状态: " + value);
    }

    @Override
    public String toString() {
        return this.value; // 返回小写字符串
    }
}