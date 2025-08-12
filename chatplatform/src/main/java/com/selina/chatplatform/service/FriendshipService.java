package com.selina.chatplatform.service;

import com.selina.chatplatform.dto.FriendDTO;
import com.selina.chatplatform.dto.FriendRequestDTO;
import com.selina.chatplatform.entity.Friendship;
import com.selina.chatplatform.enums.FriendshipStatus;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.repository.FriendshipRepository;
import com.selina.chatplatform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FriendshipService {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public boolean sendFriendRequest(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new IllegalArgumentException("不能添加自己为好友");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        User friend = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("目标用户不存在"));

        // 检查冷却期
        Optional<Friendship> existingCooldown = friendshipRepository
                .findByUserIdAndFriendId(userId, targetUserId);

        if (existingCooldown.isPresent() && existingCooldown.get().getCooldownEnd() != null
                && existingCooldown.get().getCooldownEnd().after(new Date())) {
            throw new IllegalArgumentException("冷却期未结束，无法发送请求");
        }

        Optional<Friendship> existing = friendshipRepository
                .findByUserIdAndFriendId(userId, targetUserId);

        if (existing.isPresent()) {
            Friendship fs = existing.get();
            if (fs.getStatus() == FriendshipStatus.PENDING) {
                throw new IllegalArgumentException("已存在待处理请求");
            }
            if (fs.getStatus() == FriendshipStatus.ACCEPTED) {
                throw new IllegalArgumentException("已是好友关系");
            }

            fs.setStatus(FriendshipStatus.PENDING);
            fs.setCooldownEnd(null);
            fs.setUpdatedAt(new Date());
            friendshipRepository.save(fs);
        } else {
            Friendship newFs = new Friendship();
            newFs.setUser(user);
            newFs.setFriend(friend);
            newFs.setStatus(FriendshipStatus.PENDING);
            newFs.setCreatedAt(new Date());
            newFs.setUpdatedAt(new Date());
            friendshipRepository.save(newFs);
        }
        return true;
    }

    @Transactional
    public boolean rejectFriendRequest(Long requestId) {
        Friendship request = friendshipRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("无效的请求ID"));

        if (request.getStatus() != FriendshipStatus.PENDING) {
            return false;
        }

        // 设置冷却期
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 3);

        request.setStatus(FriendshipStatus.REJECTED);
        request.setCooldownEnd(calendar.getTime());
        request.setUpdatedAt(new Date());

        friendshipRepository.save(request);
        return true;
    }

    @Transactional
    public boolean acceptFriendRequest(Long requestId) {
        Friendship request = friendshipRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("无效的请求ID"));

        if (request.getStatus() != FriendshipStatus.PENDING) {
            throw new IllegalArgumentException("非待处理请求");
        }

        // 更新主请求状态
        request.setStatus(FriendshipStatus.ACCEPTED);
        request.setUpdatedAt(new Date());

        // 创建反向关系
        Friendship reverse = new Friendship();
        reverse.setUser(request.getFriend());
        reverse.setFriend(request.getUser());
        reverse.setStatus(FriendshipStatus.ACCEPTED);
        reverse.setCreatedAt(new Date());
        reverse.setUpdatedAt(new Date());

        friendshipRepository.save(reverse);
        return true;
    }

    public List<FriendRequestDTO> getFriendRequests(Long userId) {
        return friendshipRepository
                .findByFriendIdAndStatus(userId, FriendshipStatus.PENDING)
                .stream()
                .map(fs -> {
                    FriendRequestDTO dto = new FriendRequestDTO();
                    dto.setId(fs.getId().toString());
                    dto.setRequesterId(fs.getUser().getId().toString());
                    dto.setNickname(fs.getUser().getNickname());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<FriendDTO> getFriends(Long userId) {
        return friendshipRepository
                .findByUserIdAndStatusAndIsDeleted(userId, FriendshipStatus.ACCEPTED, false)
                .stream()
                .map(fs -> {
                    FriendDTO dto = new FriendDTO();
                    dto.setId(fs.getFriend().getId().toString());
                    dto.setNickname(fs.getFriend().getNickname());
                    dto.setAvatar(Arrays.toString(fs.getFriend().getAvatar()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // 定期检查冷却期方法
    @Scheduled(fixedRate = 3600000) // 每小时运行一次
    public void checkExpiredCooldown() {
        List<Friendship> friendships = friendshipRepository.findAll();
        Date now = new Date();
        for (Friendship friendship : friendships) {
            if (friendship.getCooldownEnd() != null && friendship.getCooldownEnd().before(now)) {
                // 解除冷却期
                friendship.setCooldownEnd(null);
                friendshipRepository.save(friendship);
            }
        }
    }
}