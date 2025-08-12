package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.*;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.exception.UserNotFoundException;
import com.selina.chatplatform.repository.UserRepository;
import com.selina.chatplatform.service.RoomService;
import com.selina.chatplatform.service.UserService;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserInfoController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private UserRepository userRepository;
    // 获取用户信息
    @GetMapping("/home/{userId}/info")
    public ResponseEntity<UserInfoResponse> getUserHomeInfo(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            UserInfoResponse response = new UserInfoResponse();
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar() != null ? "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(user.getAvatar()) : null);
            response.setFriendCount(userService.getFriendCount(userId));
            response.setRoomCount(userService.getRoomCount(userId));
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());
            response.setIsOnline(user.getIsOnline());

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    // 获取用户信息
    @GetMapping("/my/{userId}/info")
    public ResponseEntity<UserMyInfoResponse> getUserMyInfo(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        if (user != null) {
            UserMyInfoResponse response = new UserMyInfoResponse();
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setNickname(user.getNickname());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setAvatar(user.getAvatar() != null ? "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(user.getAvatar()) : null);
            response.setBio(user.getBio());
            response.setTags(user.getTags());
            response.setFriendCount(userService.getFriendCount(userId));
            response.setRoomCount(userService.getRoomCount(userId));
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());
            response.setIsOnline(user.getIsOnline());

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build(); // 用户未找到
        }
    }

    // 更新昵称
    @PutMapping("/{userId}/update-nickname")
    public ResponseEntity<?> updateNickname(@PathVariable Long userId, @RequestBody UpdateNicknameRequest request) {
        boolean success = userService.updateNickname(userId, request.getNickname());
        return ResponseEntity.ok(new ResponseMessage(success, success ? "昵称更新成功" : "用户未找到"));
    }

    // 更新个人简介
    @PutMapping("/{userId}/update-bio")
    public ResponseEntity<?> updateBio(@PathVariable Long userId, @RequestBody UpdateBioRequest request) {
        boolean success = userService.updateBio(userId, request.getBio());
        return ResponseEntity.ok(new ResponseMessage(success, success ? "个人简介更新成功" : "用户未找到"));
    }

    // 更新标签
    @PutMapping("/{userId}/update-tags")
    public ResponseEntity<?> updateTags(@PathVariable Long userId, @RequestBody UpdateTagsRequest request) {
        boolean success = userService.updateTags(userId, request.getTags());
        return ResponseEntity.ok(new ResponseMessage(success, success ? "标签更新成功" : "用户未找到"));
    }

    // 响应类
    @Setter
    @Getter
    static class ResponseMessage {
        private boolean success;
        private String message;

        public ResponseMessage(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

    }

    // 获取已创建房间
    @GetMapping("/{userId}/created-rooms")
    public ResponseEntity<List<GetRoomsDto>> getCreatedRooms(@PathVariable Long userId) {
        List<GetRoomsDto> rooms = roomService.getCreatedRooms(userId);
        return ResponseEntity.ok(rooms);
    }

    // 获取已加入房间
    @GetMapping("/{userId}/joined-rooms")
    public ResponseEntity<List<GetRoomsDto>> getJoinedRooms(@PathVariable Long userId) {
        List<GetRoomsDto> rooms = roomService.getJoinedRooms(userId);
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/{userId}/info")
    public ResponseEntity<UserFriendInfoDTO> getUserInfo(@PathVariable Long userId) {
        try {
            UserFriendInfoDTO userInfo = userService.getUserFriendInfo(userId);
            return ResponseEntity.ok(userInfo);
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }




}