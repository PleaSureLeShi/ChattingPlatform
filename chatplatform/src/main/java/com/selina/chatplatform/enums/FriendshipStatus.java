package com.selina.chatplatform.enums;

// 友谊关系状态枚举
public enum FriendshipStatus {
    PENDING("pending"),
    ACCEPTED("accepted"),
    REJECTED("rejected"),
    REMOVED("removed");

    private final String value;

    FriendshipStatus(String value) {
        this.value = value;
    }

    public static FriendshipStatus fromValue(String value) {
        for (FriendshipStatus status : FriendshipStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) { // 忽略大小写比较
                return status;
            }
        }
        throw new IllegalArgumentException("无效的好友关系状态: " + value);
    }

    @Override
    public String toString() {
        return this.value; // 返回字符串表示
    }
}
