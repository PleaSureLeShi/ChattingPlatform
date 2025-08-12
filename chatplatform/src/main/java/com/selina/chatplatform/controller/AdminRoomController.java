package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.GetRoomsDto;
import com.selina.chatplatform.service.RoomService;
import com.selina.chatplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")

public class AdminRoomController {

    @Autowired
    private UserService userService;
    @Autowired
    private RoomService roomService;

    @GetMapping("/rooms")
    public ResponseEntity<List<GetRoomsDto>> getRoomList() {
        List<GetRoomsDto> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    @PostMapping("/users/{userId}/revoke-admin")
    public ResponseEntity<Void> revokeAdmin(@PathVariable Long userId) {
        userService.revokeAdminRole(userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<Void> setAdmin(@PathVariable Long userId) {
        userService.setAdminRole(userId);
        return ResponseEntity.ok().build();
    }
}