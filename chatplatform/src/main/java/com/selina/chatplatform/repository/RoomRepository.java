package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.Room;
import com.selina.chatplatform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    Page<Room> findAll(Pageable pageable);
    List<Room> findByOwner(User owner); // 根据房主查找房间

    // 获取所有房间并按用户数量排序
    @Query("SELECT r FROM Room r LEFT JOIN RoomUser ru ON r.id = ru.room.id GROUP BY r.id ORDER BY COUNT(ru.id) DESC")
    List<Room> findAllRoomsOrderedByUserCount();
}