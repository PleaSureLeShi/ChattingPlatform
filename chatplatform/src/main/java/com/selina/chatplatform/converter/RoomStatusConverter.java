package com.selina.chatplatform.converter;


import com.selina.chatplatform.entity.Room.RoomStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoomStatusConverter implements AttributeConverter<RoomStatus, String> {

    @Override
    public String convertToDatabaseColumn(RoomStatus attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getValue();
    }

    @Override
    public RoomStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return RoomStatus.fromValue(dbData);
    }
}