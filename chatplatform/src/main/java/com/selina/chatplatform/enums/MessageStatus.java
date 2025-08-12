package com.selina.chatplatform.enums;
public enum MessageStatus {
    ACTIVE("active"),
    DELETED("deleted");

    private final String value;

    MessageStatus(String value) {
        this.value = value;
    }

    public static MessageStatus fromValue(String value) {
        if (value == null) {
            return null; // 或者抛出异常
        }
        for (MessageStatus status : MessageStatus.values()) {
            // 这里修改为 ignore case 的比较
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的消息状态: " + value);
    }

    @Override
    public String toString() {
        return this.value; // 返回小写字符串表示
    }
}