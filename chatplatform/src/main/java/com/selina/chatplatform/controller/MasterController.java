package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.*;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.service.UserService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/master")
public class MasterController {

    @Autowired
    private UserService userService;

    @PutMapping("/users/{userId}/admin")
    public ResponseEntity<Object> updateAdminStatus(@PathVariable Long userId, @RequestBody AdminStatusRequest request) {
        Optional<User> userOpt = Optional.ofNullable(userService.getUserById(userId));

        // 检查用户是否存在
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new AdminStatusResponse("User not found")); // 用户不存在的提示信息
        }

        boolean isUpdated = userService.updateAdminStatus(userId, request.isAdmin());

        // 检查是否更新成功
        if (!isUpdated) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AdminStatusResponse("User admin status is already set to " + (request.isAdmin() ? "admin" : "normal user")));
        }

        return ResponseEntity.ok(new AdminStatusResponse("User admin status updated successfully"));
    }

    // 获取用户列表
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers() {
        List<User> users = userService.getAllUsers();

        // 转换为响应格式
        List<UserResponse> response = users.stream()
                .map(user -> new UserResponse(user.getId(), user.getAvatar(), user.getUsername(), user.getNickname(), user.getRole()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }




    // 获取管理员列表
    @GetMapping("/admins")
    public ResponseEntity<List<AdminResponse>> getAdmins() {
        List<User> admins = userService.getAllAdmins();

        // 转换为响应格式
        List<AdminResponse> response = admins.stream()
                .map(admin -> new AdminResponse(admin.getId(), admin.getUsername(), admin.getNickname(), admin.getRole()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/platform-info")
    public PlatformInfoDTO getPlatformInfo() {
        PlatformInfoDTO platformInfo = new PlatformInfoDTO();
        platformInfo.setUserCount(userService.getUserCount());
        platformInfo.setActiveUsers(userService.getActiveUsers());
        platformInfo.setRoomCount(userService.getRoomCount());
        return platformInfo; // 返回平台信息
    }
}