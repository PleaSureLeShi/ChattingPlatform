package com.selina.chatplatform.controller;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.selina.chatplatform.dto.AllRoomResponseDTO;
import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.service.RoomService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/master/rooms")
public class MasterRoomController {


    @Autowired
    private RoomService roomService;

    // 获取房间列表
    @GetMapping
    public ResponseEntity<List<AllRoomResponseDTO>> getRooms(
            @RequestParam(defaultValue = "1") int page) {

        List<Room> rooms = roomService.getRooms(page);

        List<AllRoomResponseDTO> response = rooms.stream()
                .map(room -> new AllRoomResponseDTO(
                        room.getId(),
                        room.getRoomName(),
                        room.getCreatedAt().toString(), // 格式化日期
                        room.getRoomStatus(),
                        room.getRoomStatus() == Room.RoomStatus.SUSPENDED
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // 切换房间封禁状态
    @PostMapping("/{roomId}/ban")
    public ResponseEntity<Void> toggleRoomBanStatus(@PathVariable Long roomId, @RequestBody BanRequest banRequest) {
        System.out.println("Received ban status: " + banRequest.isBanned()); // 打印接收到的封禁状态
        roomService.toggleRoomBanStatus(roomId, banRequest.isBanned());
        return ResponseEntity.status(HttpStatus.OK).build(); // 返回成功响应
    }

    @Setter
    @Getter
    public static class BanRequest {
        // 设置属性值
        // 使用 isBanned 方法符合 Java Bean 规范
        private boolean banned; // 使用小写字母开头的属性名

    }
}