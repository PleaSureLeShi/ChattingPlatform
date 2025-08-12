package com.selina.chatplatform.converter;

import com.selina.chatplatform.enums.FriendshipStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FriendshipStatusConverter implements AttributeConverter<FriendshipStatus, String> {

    @Override
    public String convertToDatabaseColumn(FriendshipStatus status) {
        if (status == null) {
            return null;
        }
        return status.toString(); // 返回小写字符串
    }

    @Override
    public FriendshipStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return FriendshipStatus.fromValue(dbData.toLowerCase());
    }
}