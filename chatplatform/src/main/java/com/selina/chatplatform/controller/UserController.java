package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.*;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.exception.UserNotFoundException;
import com.selina.chatplatform.repository.UserRepository;
import com.selina.chatplatform.service.UserService;
import com.selina.chatplatform.utils.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.*;


import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil; // 注入 JwtUtil

    @PostMapping("/register")
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterRequest registerRequest) {
        // 检查用户是否同意协议
        if (!registerRequest.isAgreement()) {
            return new ResponseEntity<>(new RegisterResponse(false, "Registration failed: please read and agree to the relevant terms and policies"), HttpStatus.BAD_REQUEST);
        }
        // 创建 User 对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setNickname(registerRequest.getNickname());
        user.setPhone(registerRequest.getPhone());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword());
    
        String result = userService.registerUser(user);
        if ("success".equals(result)) {
            return new ResponseEntity<>(new RegisterResponse(true, "Registration successful"), HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(new RegisterResponse(false, result), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto loginRequest) {
        try {
            User user = userService.authenticate(loginRequest.getAccount(), loginRequest.getPassword());
            if (user != null) {
                // 用户认证成功
                String token;
                if (loginRequest.isRemember()) { // 判断是否要记住登录
                    token = jwtUtil.generateToken(user.getUsername(), 86400000L); // 记住我，有效期 1 天
                } else {
                    token = jwtUtil.generateToken(user.getUsername(), 3600000L); // 短期 token，有效期 1 小时
                }

                return ResponseEntity.ok(new LoginResponse(true, "登录成功", token, user.getId(), user.getRole().toString(), user.getUsername(), user.getNickname(), user.getAvatar()));
            } else {
                return ResponseEntity.ok(new LoginResponse(false, "登录失败，用户名或密码错误", null, null, null, null, null, null));
            }
        } catch (DataAccessException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error: " + e.getMessage());
        }
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String account = request.get("account");
        String newPassword = request.get("newPassword");
        String confirmNewPassword = request.get("confirmNewPassword");

        if (!newPassword.equals(confirmNewPassword)) {
            return ResponseEntity.badRequest().body("Passwords do not match");
        }

        boolean success = userService.resetPassword(account, newPassword);
        if (success) {
            return ResponseEntity.ok("Password reset successful");
        } else {
            return ResponseEntity.badRequest().body("Account not found");
        }
    }

//    @PostMapping("/users/{userId}/ban")
//    public ResponseEntity<?> banUser(@PathVariable("userId") Long userId, @RequestBody BanRequestDto request) {
//        boolean isBanned = request.isBanned();
//
//        String message = userService.updateUserStatus(userId, isBanned);
//
//        return ResponseEntity.ok(new BanResponse(message));
//    }

    // 更新头像接口
    @PutMapping("/user/{userId}/avatar")
    public ResponseEntity<?> updateAvatar(
            @PathVariable Long userId,
            @RequestParam("avatarFile") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("请选择头像文件");
            }

            // 校验文件类型
            String contentType = file.getContentType();
            if (!Arrays.asList("image/png", "image/jpeg").contains(contentType)) {
                return ResponseEntity.badRequest().body("仅支持PNG和JPEG格式");
            }

            // 校验文件大小（限制2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("文件大小不能超过2MB");
            }

            // 转换并保存
            User user = userService.updateUserAvatar(userId, file.getBytes());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("头像更新失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}/avatar")
    public ResponseEntity<String> getAvatar(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在"));

        if (user.getAvatar() == null || user.getAvatar().length == 0) {
            return ResponseEntity.notFound().build();
        }

        String base64Avatar = Base64.getEncoder().encodeToString(user.getAvatar());
        String mimeType = "image/png"; // 根据实际类型调整

        return ResponseEntity.ok("data:" + mimeType + ";base64," + base64Avatar);
    }


    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers(@RequestParam(defaultValue = "1") int page) {
        List<User> users = userService.getUsers(page);
        return ResponseEntity.ok(users);
    }





    @PostMapping("/users/{userId}/ban")
    public ResponseEntity<Void> toggleBan(@PathVariable Long userId, @RequestBody Boolean isBanned) {
        userService.toggleBanUser(userId, isBanned);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}/info")
    public ResponseEntity<UserFriendInfoDTO> getUserFriendInfo(@PathVariable Long userId) {
        UserFriendInfoDTO userInfo = userService.getUserFriendInfo(userId);
        return ResponseEntity.ok(userInfo);
    }

    // 异常处理
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(404).body(ex.getMessage());
    }

}