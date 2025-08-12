package com.selina.chatplatform.dto;
import lombok.Getter;
import lombok.Setter;


@Setter
@Getter

public class RoomBanResponseDto {
    private String message;

    public RoomBanResponseDto(String message) {
        this.message = message;
    }

}
