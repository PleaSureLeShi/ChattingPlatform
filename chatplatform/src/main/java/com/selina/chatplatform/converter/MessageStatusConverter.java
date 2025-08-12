package com.selina.chatplatform.converter;

import com.selina.chatplatform.enums.MessageStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MessageStatusConverter implements AttributeConverter<MessageStatus, String> {

    @Override
    public String convertToDatabaseColumn(MessageStatus status) {
        if (status == null) {
            return null;
        }
        return status.toString(); // 返回 "active" 或 "deleted"
    }

    @Override
    public MessageStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return MessageStatus.fromValue(dbData); // 调用已存在的 fromValue 方法
    }
}