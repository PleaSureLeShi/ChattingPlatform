package com.selina.chatplatform.enums;
public enum MessageType {
    TEXT("text"),
    IMAGE("image"),
    FILE("file"),
    OTHER("other");

    private final String value;

    MessageType(String value) {
        this.value = value;
    }

    public static MessageType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (MessageType type : MessageType.values()) {
            if (type.value.equalsIgnoreCase(value)) { // 支持大小写不敏感
                return type;
            }
        }
        throw new IllegalArgumentException("无效的消息类型: " + value);
    }

  @Override
    public String toString() {
        return this.value; // 返回字符串表示
    }

    public String getValue() {
        return this.value;
    }
}