package com.selina.chatplatform.service;

import com.selina.chatplatform.dto.UserFriendInfoDTO;
import com.selina.chatplatform.entity.User;
import com.selina.chatplatform.exception.UserNotFoundException;
import com.selina.chatplatform.repository.FriendshipRepository;
import com.selina.chatplatform.repository.RoomRepository;
import com.selina.chatplatform.repository.RoomUserRepository;
import com.selina.chatplatform.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private  FriendshipRepository friendshipRepository;
    @Autowired
    private  RoomUserRepository roomUserRepository;
    @Autowired
    private RoomRepository roomRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    public List<User> getUsers(int page) {
        Pageable pageable = PageRequest.of(page - 1, 10);
        return userRepository.findAll(pageable).getContent();
    }

    public User findUserById(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.orElse(null);
    }

    public void setAdminRole(Long userId) {
        User user = findUserById(userId);
        if (user != null) {
            user.setRole(2); // 设为管理员
            userRepository.save(user);
        }
    }

    public void revokeAdminRole(Long userId) {
        User user = findUserById(userId);
        if (user != null) {
            user.setRole(3); // 恢复为用户
            userRepository.save(user);
        }
    }

    public void toggleBanUser(Long userId, boolean isBanned) {
        User user = findUserById(userId);
        if (user != null) {
            user.setStatus(isBanned ? 0 : 1);
            userRepository.save(user);
        }
    }
    //注册新用户
    public String registerUser(User user) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return "用户名已被使用";
        }
        
        // 检查手机号是否已存在
        if (userRepository.findByPhone(user.getPhone()).isPresent()) {
            return "手机号已被使用";
        }
        
        // 检查邮箱是否已存在
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return "邮箱已被使用";
        }

        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(3); // 默认角色为普通用户
        user.setStatus(1); // 默认状态为正常
        user.setCreatedAt(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
    
        userRepository.save(user);
        return "success";
    }

    //登录验证

    public User authenticate(String account, String password) {
        // 按用户名查找用户
        Optional<User> userOpt = userRepository.findByUsername(account);

        // 如果找不到用户，按手机号查找
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByPhone(account);
        }

        // 如果仍然找不到，按邮箱查找
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(account);
        }

        // 检查密码
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                user.setLastLoginAt(new Date());
                userRepository.save(user);
                return user; // 返回用户对象
            }
        }
        return null;  // 登录失败
    }
    //重置密码
    public boolean resetPassword(String account, String newPassword) {
        Optional<User> userOpt = userRepository.findByPhone(account);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(account);
        }

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword)); // 密码加密
            user.setFailedAttempts(0); // 重置失败尝试次数
            user.setUpdatedAt(new Date());
            userRepository.save(user);
            return true; // 重置密码成功
        }

        return false; // 没有该用户
    }

    //升职管理员
    public boolean updateAdminStatus(Long userId, boolean isAdmin) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            int currentRole = user.getRole(); // 获取当前角色
            int newRole = isAdmin ? 2 : 3; // 判断新角色：2=管理员，3=普通用户

            // 如果当前角色与新角色相同，返回 false
            if (currentRole == newRole) {
                return false; // 表示没有变化
            }

            user.setRole(newRole); // 更新角色
            userRepository.save(user); // 保存更新后的用户信息
            return true; // 表示更新成功
        }
        return false; // 更新失败，用户未找到
    }
    // 更新用户封禁状态
    public String updateUserStatus(Long userId, boolean isBanned) {
        // 根据用户 ID 查找用户
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 根据 isBanned 参数更新用户状态
            user.setStatus(isBanned ? 0 : 1); // 0=封禁，1=正常
            userRepository.save(user); // 保存更改
            return "用户状态更新成功";
        } else {
            return "用户未找到"; // 用户不存在
        }
    }


    // 获取所有用户
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 获取所有管理员
    public List<User> getAllAdmins() {
        return userRepository.findByRole(2);
    }

    public List<User> getAdmins(int page) {
        int size = 10; // 每页显示的管理员数量
        return userRepository.findByRole(2); // 假设 2 代表管理员角色
    }


    // 根据用户ID获取用户信息
    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElse(null); // 查找用户，如果不存在返回null
    }

    // 更新用户昵称
    public boolean updateNickname(Long userId, String nickname) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setNickname(nickname);
            userRepository.save(user);
            return true;
        }
        return false; // 用户未找到
    }

    // 更新个人简介
    public boolean updateBio(Long userId, String bio) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setBio(bio);
            userRepository.save(user);
            return true;
        }
        return false; // 用户未找到
    }

    // 更新标签
    public boolean updateTags(Long userId, List<String> tags) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setTags(String.join(",", tags)); // 将标签数组转换为字符串
            userRepository.save(user);
            return true;
        }
        return false; // 用户未找到
    }

    //更新头像
    @Transactional
    public User updateUserAvatar(Long userId, byte[] avatarData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("用户不存在"));

        user.setAvatar(avatarData);
        return userRepository.save(user);
    }

    public UserFriendInfoDTO getUserFriendInfo(Long userId) {
        // 查询用户基本信息
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("用户不存在，ID: " + userId));

        // 查询好友数量
        int friendCount = friendshipRepository.countActiveFriendsByUserId(userId);

        // 查询加入的房间数
        int roomCount = roomUserRepository.countRoomsByUserId(userId);

        // 构建DTO
        return UserFriendInfoDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(convertAvatar(user.getAvatar())) // 头像转换逻辑
                .friendCount(friendCount)
                .roomCount(roomCount)
                .role(user.getRole())
                .status(user.getStatus())
                .isOnline(user.getIsOnline())
                .build();
    }

    // 处理头像转换
    private String convertAvatar(byte[] avatarBytes) {
        // byte数组转换为String
        return (avatarBytes != null) ? "data:image/png;base64," + Base64.getEncoder().encodeToString(avatarBytes) : null;
    }

    public int getFriendCount(Long userId) {
        return friendshipRepository.countActiveFriendsByUserId(userId);
    }

    public int getRoomCount(Long userId) {
        return roomUserRepository.countRoomsByUserId(userId);
    }

    public boolean existsById(Long userId) {
        return userRepository.existsById(userId);
    }

    // 获取用户总数
    public Long getUserCount() {
        return userRepository.count(); // 确保 repository 中有 count() 方法
    }

    // 获取近七天活跃用户数
    public Long getActiveUsers() {
        // 计算七天前的日期
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Date date = Date.from(sevenDaysAgo.atZone(ZoneId.systemDefault()).toInstant());

        // 调用 repository 方法
        return userRepository.countActiveUsersLastSevenDays(date);
    }

    // 获取房间总数
    public Long getRoomCount() {
        return roomRepository.count(); // 确保 repository 中有 count() 方法
    }
}