package com.selina.chatplatform.controller;

import com.selina.chatplatform.dto.FriendDTO;
import com.selina.chatplatform.dto.FriendRequestDTO;
import com.selina.chatplatform.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class FriendController {
    @Autowired
    private FriendshipService friendshipService;

    @PostMapping("/api/{userId}/friends/requests")
    public ResponseEntity<?> sendFriendRequest(
            @PathVariable Long userId,
            @RequestBody Map<String, Long> request) {

        Long targetUserId = request.get("targetUserId");
        try {
            boolean result = friendshipService.sendFriendRequest(userId, targetUserId);
            return ResponseEntity.ok(Map.of(
                    "success", result,
                    "message", result ? "好友请求已发送" : "请求处理失败"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/api/friends/requests/{requestId}/reject")
    public ResponseEntity<?> rejectFriendRequest(@PathVariable Long requestId) {
        boolean success = friendshipService.rejectFriendRequest(requestId);
        return ResponseEntity.ok(Map.of("success", success));
    }

    @PostMapping("/api/friends/requests/{requestId}/accept")
    public ResponseEntity<?> acceptFriendRequest(@PathVariable Long requestId) {
        boolean success = friendshipService.acceptFriendRequest(requestId);
        return ResponseEntity.ok(Map.of("success", success));
    }

    @GetMapping("/api/{userId}/friends/requests")
    public ResponseEntity<List<FriendRequestDTO>> getFriendRequests(@PathVariable Long userId) {
        List<FriendRequestDTO> requests = friendshipService.getFriendRequests(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/api/{userId}/friends")
    public ResponseEntity<List<FriendDTO>> getFriends(@PathVariable Long userId) {
        List<FriendDTO> friends = friendshipService.getFriends(userId);
        return ResponseEntity.ok(friends);
    }

}