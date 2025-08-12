package com.selina.chatplatform.service;

import com.selina.chatplatform.dto.GetRoomsDto;
import com.selina.chatplatform.dto.RoomCreateDto;
import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.entity.RoomUser;
import com.selina.chatplatform.enums.UserStatus;
import com.selina.chatplatform.exception.RoomCreationException;
import com.selina.chatplatform.repository.RoomRepository;
import com.selina.chatplatform.repository.UserRepository;
import com.selina.chatplatform.repository.RoomUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class RoomService {
        @Autowired
        private RoomRepository roomRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private RoomUserRepository roomUserRepository;

    //新建房间
    public Room createRoom(RoomCreateDto roomDTO) throws RoomCreationException {
        // 查找房主
        User owner = userRepository.findById(roomDTO.getOwner_id())
                .orElseThrow(RoomCreationException::userNotFound);

        // 创建房间对象
        Room room = new Room();
        room.setRoomName(roomDTO.getRoom_name());
        room.setRoomDescription(roomDTO.getRoom_desc());
        room.setRoomType(roomDTO.getRoom_type());

        // 设置房间状态
        try {
            room.setRoomStatus(Room.RoomStatus.fromValue(roomDTO.getRoom_status()));
        } catch (IllegalArgumentException e) {
            throw RoomCreationException.invalidRoomStatus();
        }

        room.setMaxMembers(roomDTO.getMax_members());
        room.setOwner(owner);
        room.setCreatedAt(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant())); // 当前时间

        // 保存房间
        try {
            Room createdRoom = roomRepository.save(room);

            if (createdRoom.getId() == null) {
                throw new RoomCreationException("房间创建失败，ID 为 null");
            }

            // 创建 RoomUser
            RoomUser roomUser = new RoomUser();
            roomUser.setRoom(createdRoom);
            roomUser.setUser(owner);
            roomUser.setIsOwner(true);
            roomUser.setStatus(UserStatus.ACTIVE);
            roomUser.setJoinedAt(new Date());

            roomUserRepository.save(roomUser); // 保存房主信息

            return createdRoom; // 返回创建的房间
        } catch (DataIntegrityViolationException e) {
            throw RoomCreationException.duplicateRoomName();
        } catch (Exception e) {
            throw new RoomCreationException("房间创建过程中出现错误： " + e.getMessage(), e);
        }
    }

    //获取所有房间
    public List<GetRoomsDto> getAllRooms() {
        List<Room> rooms = roomRepository.findAll(); // 获取所有房间

        return rooms.stream().map(this::convertToDTO).collect(Collectors.toList());
    }



    private GetRoomsDto convertToDTO(Room room) {
        GetRoomsDto roomDTO = new GetRoomsDto();
        roomDTO.setId(room.getId());
        roomDTO.setName(room.getRoomName());
        roomDTO.setOwner(room.getOwner() != null ? room.getOwner().getUsername() : "Unknown"); // 获取房主名字
        roomDTO.setUserCount(getCurrentUserCount(room));
        return roomDTO;
    }

    public List<Room> getRooms(int page) {
        int pageSize = 10; // 每页10个房间
        Page<Room> roomPage = roomRepository.findAll(PageRequest.of(page - 1, pageSize));
        return roomPage.getContent(); // 返回当前页的内容
    }

    public void updateRoomBanStatus(Long roomId, boolean isBanned) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new RuntimeException("房间未找到"));
        // 根据封禁状态切换房间状态
        if (isBanned) {
            room.setRoomStatus(Room.RoomStatus.SUSPENDED);
        } else {
            room.setRoomStatus(Room.RoomStatus.PUBLIC); // 可选择恢复为其他状态
        }
        roomRepository.save(room);
    }

    //封禁房间
    @Transactional

    public String toggleRoomBanStatus(Long roomId, boolean isBanned) {
        System.out.println("Room ID: " + roomId + ", isBanned: " + isBanned); // Debug
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("房间不存在，ID: " + roomId));

        room.setRoomStatus(isBanned ? Room.RoomStatus.SUSPENDED : Room.RoomStatus.PUBLIC);
        roomRepository.save(room);
        return null;
    }
    // 获取用户已创建的房间
    public List<GetRoomsDto> getCreatedRooms(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            List<Room> rooms = roomRepository.findByOwner(user); // 按照房主查找房间
            return rooms.stream().map(this::convertToRoomDTO).collect(Collectors.toList());
        }
        return List.of(); // 返回空列表
    }

    // 获取用户已加入的房间
    public List<GetRoomsDto> getJoinedRooms(Long userId) {
        List<RoomUser> roomUsers = roomUserRepository.findByUserId(userId); // 查找用户所在房间
        return roomUsers.stream()
                .map(roomUser -> convertToRoomDTO(roomUser.getRoom())) // 获取房间
                .collect(Collectors.toList());
    }

    // 转换房间实体为 DTO
    private GetRoomsDto convertToRoomDTO(Room room) {
        GetRoomsDto roomDTO = new GetRoomsDto();
        roomDTO.setId(room.getId());
        roomDTO.setName(room.getRoomName());
        roomDTO.setOwner(room.getOwner() != null ? room.getOwner().getUsername() : "Unknown");
        roomDTO.setUserCount(getCurrentUserCount(room)); // 获取当前用户数量
        return roomDTO;
    }

    // 获取当前用户数量
    private Integer getCurrentUserCount(Room room) {
        return roomUserRepository.countByRoom(room);
    }
    public boolean existsById(Long roomId) {
        return roomRepository.existsById(roomId);
    }

    public boolean UserInRoom(Long userId, Long roomId) {
        return roomUserRepository.existsByRoomIdAndUserId(roomId, userId);
    }

    public List<Room> findAllRoomsOrderedByUserCount() {
        return roomRepository.findAllRoomsOrderedByUserCount();
    }
    }