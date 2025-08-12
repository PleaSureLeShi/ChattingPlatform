

package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    //登录或者注册使用的查询
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    Optional<User> findByEmail(String email);

    //管理员找所有人
    List<User> findByRole(Integer role); // 根据角色查找用户

    User findById(long id);

    //,/api/master/platform-info（已弃用）
    long count(); // 查询用户总数

    //,/api/master/platform-info（已弃用）
    long countByIsOnline(boolean isOnline); // 查询活跃用户数

    @Query("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :sevenDaysAgo")
    Long countActiveUsersLastSevenDays(Date sevenDaysAgo);

}