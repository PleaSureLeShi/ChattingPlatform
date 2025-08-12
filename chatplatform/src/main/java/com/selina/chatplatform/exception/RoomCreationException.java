package com.selina.chatplatform.exception;

public class RoomCreationException extends RuntimeException {

    // 默认构造器
    public RoomCreationException() {
        super("房间创建失败");
    }

    // 带详细信息的构造器
    public RoomCreationException(String message) {
        super(message);
    }

    // 构造器
    public RoomCreationException(String message, Throwable cause) {
        super(message, cause);
    }

    // 静态方法，常见的异常
    public static RoomCreationException userNotFound() {
        return new RoomCreationException("房主未找到");
    }

    public static RoomCreationException invalidRoomStatus() {
        return new RoomCreationException("无效的房间状态");
    }

    public static RoomCreationException duplicateRoomName() {
        return new RoomCreationException("房间名称已存在，无法创建重复的房间");
    }
}