package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.AdminResponse;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.service.UserService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admins")
public class AdminController {

    @Autowired
    private UserService userService;


    @GetMapping
    public ResponseEntity<Map<String, Object>> getAdmins(@RequestParam(defaultValue = "1") int page) {
        List<User> admins = userService.getAdmins(page);

        Map<String, Object> response = new HashMap<>();
        response.put("admins", admins);
        response.put("total", admins.size()); // 可以改为从数据库获取总数

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{adminId}/revoke")
    public ResponseEntity<Void> revokeAdmin(@PathVariable Long adminId) {
        userService.revokeAdminRole(adminId);
        return ResponseEntity.ok().build();
    }


}