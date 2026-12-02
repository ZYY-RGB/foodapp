package com.foodapp.service;

import com.foodapp.dto.LoginRequest;
import com.foodapp.dto.LoginResponse;
import com.foodapp.dto.RegisterRequest;
import com.foodapp.model.User;

import java.util.List;

public interface UserService {
    LoginResponse login(LoginRequest loginRequest);
    
    int register(RegisterRequest registerRequest);
    
    User getUserInfo(Long userId);
    
    boolean checkUsernameExists(String username);
    
    boolean checkEmailExists(String email);
    
    boolean checkPhoneExists(String phone);
    
    /**
     * 创建一个管理员账号
     * @param username 用户名
     * @param password 密码
     * @return 创建的管理员用户
     */
    User createAdminAccount(String username, String password);
    
    /**
     * 更新用户的管理员状态
     * @param userId 用户ID
     * @param isAdmin 是否设为管理员
     * @return 操作是否成功
     */
    boolean updateAdminStatus(Long userId, Boolean isAdmin);
    
    /**
     * 获取用户列表
     * @param username 用户名筛选条件（可选）
     * @param status 状态筛选条件（可选）
     * @param role 角色筛选条件（可选）
     * @return 用户列表
     */
    List<User> getUserList(String username, Integer status, String role);
    
    /**
     * 删除用户
     * @param userId 用户ID
     * @return 操作是否成功
     */
    boolean deleteUser(Long userId);
    
    /**
     * 批量删除用户
     * @param userIds 用户ID列表
     * @return 操作是否成功
     */
    boolean batchDeleteUsers(List<Long> userIds);
    
    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 操作是否成功
     */
    boolean updateUser(User user);
    
    /**
     * 修改用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作是否成功
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
} 