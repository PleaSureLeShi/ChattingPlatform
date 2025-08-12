package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    // 可以根据需要添加自定义查询方法，例如查询某个房间的所有消息
}