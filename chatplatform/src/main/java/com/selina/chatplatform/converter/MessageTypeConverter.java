package com.selina.chatplatform.converter;

import com.selina.chatplatform.enums.MessageType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MessageTypeConverter implements AttributeConverter<MessageType, String> {

    @Override
    public String convertToDatabaseColumn(MessageType type) {
        if (type == null) {
            return null;
        }
        return type.toString(); // 返回 "text"、"image"、"file" 或 "other"
    }

    @Override
    public MessageType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return MessageType.fromValue(dbData); // 调用已存在的 fromValue 方法
    }
}