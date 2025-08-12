package com.selina.chatplatform.service;

import com.selina.chatplatform.dto.RoomMemberDto;
import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.entity.RoomUser;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.repository.RoomRepository;
import com.selina.chatplatform.repository.RoomUserRepository;
import com.selina.chatplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomUserService {

    @Autowired
    private RoomUserRepository roomUserRepository;

    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserRepository userRepository;


    // 用户已加入的房间
    public List<Room> findJoinedRoomsByUserId(Long userId) {
        List<RoomUser> roomUsers = roomUserRepository.findByUserId(userId);
        return roomUsers.stream().map(RoomUser::getRoom).toList();
    }

    // 获取房间成员信息
    public List<RoomMemberDto> findMembersByRoomId(Long roomId) {
        List<RoomUser> roomUsers = roomUserRepository.findByRoomId(roomId);
        return roomUsers.stream().map(roomUser -> {
            RoomMemberDto memberDto = new RoomMemberDto();
            memberDto.setId(String.valueOf(roomUser.getUser().getId()));
            memberDto.setNickname(roomUser.getUser().getNickname());
            memberDto.setAvatar(Arrays.toString(roomUser.getUser().getAvatar()));
            return memberDto;
        }).collect(Collectors.toList());
    }

    // 加入房间
    public String enterRoom(Long roomId, Long userId) {
        Room room = roomRepository.findById(roomId).orElse(null);
        User user = userRepository.findById(userId).orElse(null); // 确保用户存在

        if (room == null) {
            return "{\"message\": \"加入失败：房间不存在\"}";
        }

        if (user == null) {
            return "{\"message\": \"加入失败：用户不存在\"}";
        }

        RoomUser roomUser = new RoomUser();
        roomUser.setRoom(room);
        roomUser.setUser(user); // 使用已持久化的 User 实例
        roomUser.setJoinedAt(new Date());

        roomUserRepository.save(roomUser);
        return "{\"message\": \"加入成功\"}";
    }

    // 退出房间
    public String exitRoom(Long roomId, Long userId) {
        RoomUser roomUser = roomUserRepository.findByRoomIdAndUserId(roomId, userId); // 创建此方法以查找特定房间和用户的关系

        if (roomUser == null) {
            return "{\"message\": \"退出失败：用户不在房间中\"}";
        }

        roomUserRepository.delete(roomUser);
        return "{\"message\": \"已退出房间\"}";
    }
}