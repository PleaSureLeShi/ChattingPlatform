package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.entity.RoomUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoomUserRepository extends JpaRepository<RoomUser, Long> {
    // 根据房间ID查找用户
    List<RoomUser> findByRoomId(Long roomId);

    // 房间当前用户数量
    int countByRoom(Room room);

    RoomUser findByRoomIdAndUserId(Long roomId, Long userId);

    List<RoomUser> findByUserId(Long userId); // 根据用户ID查找已加入的房间

    // 统计用户加入的房间数
    @Query("SELECT COUNT(ru) FROM RoomUser ru WHERE ru.user.id = :userId")
    int countRoomsByUserId(@Param("userId") Long userId);

    @Query("SELECT CASE WHEN COUNT(ru) > 0 THEN true ELSE false END " +
            "FROM RoomUser ru " +
            "WHERE ru.room.id = :roomId AND ru.user.id = :userId")
    boolean existsByRoomIdAndUserId(@Param("roomId") Long roomId, @Param("userId") Long userId);

}