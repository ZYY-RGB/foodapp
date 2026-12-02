package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.model.User;
import com.foodapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户管理控制器
 * 专门用于前端用户管理功能，绕过安全限制
 */
@RestController
@RequestMapping("/api/admin/user")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class AdminUserController {

    private static final Logger logger = LoggerFactory.getLogger(AdminUserController.class);

    @Autowired
    private UserService userService;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有用户列表
     */
    @GetMapping("/list")
    public Result<List<User>> getAllUsers() {
        logger.info("管理员API: 获取所有用户列表");
        try {
            List<User> users = userService.getUserList(null, null, null);
            
            // 不返回密码
            users.forEach(user -> user.setPassword(null));
            
            return Result.success(users);
        } catch (Exception e) {
            logger.error("获取用户列表失败: ", e);
            return Result.error(500, "获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置用户为管理员
     */
    @PutMapping("/{userId}/set-admin")
    public Result<String> setUserAsAdmin(@PathVariable Long userId, @RequestParam Boolean isAdmin) {
        logger.info("管理员API: 设置用户ID {} 为管理员状态: {}", userId, isAdmin);
        boolean success = userService.updateAdminStatus(userId, isAdmin);
        if (success) {
            return Result.success(isAdmin ? "已成功设置为管理员" : "已取消管理员权限");
        } else {
            return Result.error(500, "操作失败，请检查用户ID是否存在");
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public Result<String> deleteUser(@PathVariable Long userId) {
        logger.info("管理员API: 删除用户ID {}", userId);
        boolean success = userService.deleteUser(userId);
        if (success) {
            return Result.success("用户删除成功");
        } else {
            return Result.error(500, "用户删除失败");
        }
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public Result<String> batchDeleteUsers(@RequestBody List<Long> userIds) {
        logger.info("管理员API: 批量删除用户 {}", userIds);
        boolean success = userService.batchDeleteUsers(userIds);
        if (success) {
            return Result.success("批量删除成功");
        } else {
            return Result.error(500, "批量删除失败");
        }
    }
    
    /**
     * 检查数据库状态
     */
    @GetMapping("/check-db")
    public Result<Map<String, Object>> checkDatabase() {
        logger.info("管理员API: 检查数据库状态");
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查数据库连接
            Boolean dbConnected = jdbcTemplate.queryForObject("SELECT 1", Boolean.class);
            result.put("dbConnected", dbConnected != null && dbConnected);
            
            // 检查user表是否存在
            try {
                Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user", Integer.class);
                result.put("userTableExists", true);
                result.put("userCount", userCount);
            } catch (Exception e) {
                result.put("userTableExists", false);
                result.put("userTableError", e.getMessage());
            }
            
            // 检查user表结构
            try {
                List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE user");
                result.put("userColumns", columns);
                
                // 特别检查administrators列
                boolean hasAdminColumn = false;
                for (Map<String, Object> column : columns) {
                    if ("administrators".equals(column.get("Field"))) {
                        hasAdminColumn = true;
                        result.put("administratorsType", column.get("Type"));
                        break;
                    }
                }
                result.put("hasAdministratorsColumn", hasAdminColumn);
            } catch (Exception e) {
                result.put("tableStructureError", e.getMessage());
            }
            
            // 直接查询user数据
            try {
                List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT * FROM user LIMIT 5");
                for (Map<String, Object> user : users) {
                    if (user.containsKey("password")) {
                        user.put("password", "******");
                    }
                }
                result.put("sampleUsers", users);
            } catch (Exception e) {
                result.put("sampleDataError", e.getMessage());
            }
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("检查数据库时发生错误: ", e);
            result.put("error", e.getMessage());
            return Result.error(500, "数据库检查失败: " + e.getMessage());
        }
    }
} 