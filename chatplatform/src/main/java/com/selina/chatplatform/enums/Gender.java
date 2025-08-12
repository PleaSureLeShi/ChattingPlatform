package com.selina.chatplatform.enums;

public enum Gender {
    M("男"), // Male
    F("女"), // Female
    O("其他"); // Other

    private final String value;

    Gender(String value) {
        this.value = value;
    }

    public static Gender fromValue(String value) {
        for (Gender gender : Gender.values()) {
            if (gender.name().equalsIgnoreCase(value)) {
                return gender;
            }
        }
        throw new IllegalArgumentException("无效的性别: " + value);
    }

    @Override
    public String toString() {
        return this.value; // 返回中文描述
    }
}
