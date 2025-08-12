package com.selina.chatplatform.controller;



import com.selina.chatplatform.dto.*;
import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.service.RoomService;
import com.selina.chatplatform.exception.RoomCreationException; // 自定义异常
import com.selina.chatplatform.service.RoomUserService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomController {

    @Autowired
    private RoomService roomService;
    @Autowired
    private RoomUserService roomUserService;

    // 创建房间
    @PostMapping("/rooms")
    public ResponseEntity<RoomResponse> createRoom(@RequestBody RoomCreateDto roomDTO) {
        try {
            Room createdRoom = roomService.createRoom(roomDTO);
            return ResponseEntity.ok(new RoomResponse(true, createdRoom.getId(), "房间创建成功"));
        } catch (RoomCreationException e) {
            return ResponseEntity.badRequest().body(new RoomResponse(false, null, e.getMessage()));
        }
    }

    //查找所有房间
    @GetMapping("/rooms/hot")
    public ResponseEntity<List<GetRoomsDto>> getRoomList() {
        List<GetRoomsDto> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    // 切换房间封禁状态
    @PostMapping("/{roomId}/ban")
    public ResponseEntity<?> banRoom(@PathVariable Long roomId, @RequestBody RoomBanRequestDto requestDTO) {
        String message = roomService.toggleRoomBanStatus(roomId, requestDTO.getIsBanned());
        return ResponseEntity.ok().body(new RoomBanResponseDto(message)); // 返回响应
    }


    // 获取热门房间
    @GetMapping("/rooms/room/hot")
    public ResponseEntity<List<Room>> getHotRooms() {
        List<Room> hotRooms = roomService.findAllRoomsOrderedByUserCount();
        return ResponseEntity.ok(hotRooms);
    }

    // 获取房间成员
    @GetMapping("/rooms/{roomId}/members")
    public ResponseEntity<List<RoomMemberDto>> getRoomMembers(@PathVariable("roomId") Long roomId) {
        List<RoomMemberDto> members = roomUserService.findMembersByRoomId(roomId);
        return ResponseEntity.ok(members);
    }


    // 加入房间
    @PostMapping("/rooms/{roomId}/enter")
    public ResponseEntity<?> enterRoom(@PathVariable Long roomId, @RequestBody UserIdRequest userIdRequest) {
        Long userId = userIdRequest.getUserId();

        // 执行加入房间逻辑
        String message = roomUserService.enterRoom(roomId, userId);
        return ResponseEntity.ok().body(message);
    }

    // 退出房间
    @PostMapping("/rooms/{roomId}/exit")
    public ResponseEntity<?> exitRoom(@PathVariable Long roomId, @RequestBody UserIdRequest userIdRequest) {
        Long userId = userIdRequest.getUserId();

        // 执行退出房间逻辑
        String message = roomUserService.exitRoom(roomId, userId);
        return ResponseEntity.ok().body(message);
    }
//
//    // 获取已加入房间
//    @GetMapping("/user/{userId}/joined-rooms")
//    public ResponseEntity<List<Room>> getJoinedRooms(@PathVariable("userId") Long userId) {
//        List<Room> joinedRooms = roomUserService.findJoinedRoomsByUserId(userId);
//        return ResponseEntity.ok(joinedRooms);
//    }

}