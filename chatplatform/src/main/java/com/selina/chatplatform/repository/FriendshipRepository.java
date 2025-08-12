package com.selina.chatplatform.repository;

import com.selina.chatplatform.entity.Friendship;
import com.selina.chatplatform.enums.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    // 统计有效好友数量
    @Query("SELECT COUNT(f) FROM Friendship f WHERE " +
            "((f.user.id = :userId AND f.friend.id = f.friend.id) OR " +
            "(f.friend.id = :userId AND f.user.id = f.user.id)) " +
            "AND f.status = 'ACCEPTED' AND f.isDeleted = false")
    int countActiveFriendsByUserId(@Param("userId") Long userId);

    List<Friendship> findByUserIdAndStatus(Long userId, FriendshipStatus status);
    List<Friendship> findByFriendIdAndStatus(Long friendId, FriendshipStatus status);
    Optional<Friendship> findByUserIdAndFriendId(Long userId, Long friendId);

    List<Friendship> findByUserIdAndStatusAndIsDeleted(
            Long userId, FriendshipStatus status, Boolean isDeleted);


}