package com.foodapp.service.impl;

import com.foodapp.dto.LoginRequest;
import com.foodapp.dto.LoginResponse;
import com.foodapp.dto.RegisterRequest;
import com.foodapp.mapper.UserMapper;
import com.foodapp.model.User;
import com.foodapp.service.UserService;
import com.foodapp.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    public static final String ADMIN_ROLE = "管理员";
    public static final String USER_ROLE = "普通用户";

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userMapper.findByUsername(loginRequest.getUsername());
        
        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return null;
        }
        
        String token = jwtUtil.generateToken(user.getUsername());
        
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getAvatar(), user.getAdministrators());
    }
    
    @Override
    public int register(RegisterRequest registerRequest) {
        if (checkUsernameExists(registerRequest.getUsername())) {
            return -1; // Username already exists
        }
        
        if (registerRequest.getEmail() != null && checkEmailExists(registerRequest.getEmail())) {
            return -2; // Email already exists
        }
        
        if (registerRequest.getPhone() != null && checkPhoneExists(registerRequest.getPhone())) {
            return -3; // Phone already exists
        }
        
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setAvatar("default-avatar.png");
        user.setStatus(1);
        user.setAdministrators(USER_ROLE); // 设置为普通用户
        
        return userMapper.insert(user);
    }
    
    @Override
    public User getUserInfo(Long userId) {
        return userMapper.findById(userId);
    }
    
    @Override
    public boolean checkUsernameExists(String username) {
        return userMapper.checkUsernameExists(username) > 0;
    }
    
    @Override
    public boolean checkEmailExists(String email) {
        return userMapper.checkEmailExists(email) > 0;
    }
    
    @Override
    public boolean checkPhoneExists(String phone) {
        return userMapper.checkPhoneExists(phone) > 0;
    }
    
    @Override
    public User createAdminAccount(String username, String password) {
        // 检查用户名是否已存在
        if (checkUsernameExists(username)) {
            // 如果已存在，就尝试更新该用户为管理员
            User existingUser = userMapper.findByUsername(username);
            if (existingUser != null) {
                existingUser.setAdministrators(ADMIN_ROLE);
                userMapper.update(existingUser);
                return existingUser;
            }
            return null;
        }
        
        // 创建新的管理员用户
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setEmail(username + "@foodapp.com");
        admin.setPhone("13800138000");
        admin.setAvatar("admin-avatar.png");
        admin.setStatus(1);
        admin.setAdministrators(ADMIN_ROLE);
        
        int result = userMapper.insert(admin);
        if (result > 0) {
            return userMapper.findByUsername(username);
        }
        
        return null;
    }
    
    @Override
    public boolean updateAdminStatus(Long userId, Boolean isAdmin) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        user.setAdministrators(isAdmin ? ADMIN_ROLE : USER_ROLE);
        return userMapper.update(user) > 0;
    }
    
    @Override
    public List<User> getUserList(String username, Integer status, String role) {
        // 直接从数据库获取所有用户
        List<User> users = userMapper.getAllUsers();
        if (users == null) {
            return new ArrayList<>();
        }
        return users;
    }
    
    @Override
    public boolean deleteUser(Long userId) {
        // 防止删除admin用户或当前登录用户
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        // 根据实际需求定义哪些用户不能删除的规则
        if ("admin".equals(user.getUsername())) {
            return false;
        }
        
        return userMapper.delete(userId) > 0;
    }
    
    @Override
    public boolean batchDeleteUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return false;
        }
        
        // 过滤掉admin用户ID
        List<Long> filteredIds = userIds.stream()
            .filter(id -> {
                User user = userMapper.findById(id);
                return user != null && !"admin".equals(user.getUsername());
            })
            .collect(Collectors.toList());
        
        if (filteredIds.isEmpty()) {
            return false;
        }
        
        return userMapper.batchDelete(filteredIds) > 0;
    }
    
    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        
        User existingUser = userMapper.findById(user.getId());
        if (existingUser == null) {
            return false;
        }
        
        // 判断用户名是否已存在，但排除自己
        if (!existingUser.getUsername().equals(user.getUsername()) && 
            userMapper.checkUsernameExists(user.getUsername()) > 0) {
            return false;
        }
        
        // 判断邮箱是否已存在，但排除自己
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail()) && 
            userMapper.checkEmailExists(user.getEmail()) > 0) {
            return false;
        }
        
        // 判断电话是否已存在，但排除自己
        if (user.getPhone() != null && !user.getPhone().equals(existingUser.getPhone()) && 
            userMapper.checkPhoneExists(user.getPhone()) > 0) {
            return false;
        }
        
        // 如果密码字段为空，使用原密码（这是编辑用户时的情况）
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(existingUser.getPassword());
        } else {
            // 如果提供了新密码，进行加密
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        return userMapper.update(user) > 0;
    }


    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        // 获取用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            logger.error("用户不存在: userId={}", userId);
            return false;
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            logger.error("旧密码错误: userId={}", userId);
            return false;
        }

        // 加密新密码
        String encodedNewPassword = passwordEncoder.encode(newPassword);

        // 更新密码
        int result = userMapper.updatePassword(userId, encodedNewPassword);

        if (result > 0) {
            logger.info("密码修改成功: userId={}", userId);
            return true;
        } else {
            logger.error("密码修改失败: userId={}", userId);
            return false;
        }
    }

} 