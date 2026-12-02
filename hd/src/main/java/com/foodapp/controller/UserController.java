package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.dto.LoginRequest;
import com.foodapp.dto.LoginResponse;
import com.foodapp.dto.RegisterRequest;
import com.foodapp.model.User;
import com.foodapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            logger.info("收到登录请求: username={}", loginRequest.getUsername());
            
            // 验证请求参数
            if (loginRequest.getUsername() == null || loginRequest.getUsername().trim().isEmpty()) {
                logger.warn("登录失败: 用户名为空");
                return Result.error(400, "用户名不能为空");
            }
            if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
                logger.warn("登录失败: 密码为空");
                return Result.error(400, "密码不能为空");
            }
            
            // 调用服务进行登录认证
            LoginResponse loginResponse = userService.login(loginRequest);
            
            if (loginResponse == null) {
                logger.warn("登录失败: 无效的用户名或密码: username={}", loginRequest.getUsername());
                return Result.error(401, "无效的用户名或密码");
            }
            
            // 添加默认值，防止空指针
            if (loginResponse.getUserId() == null) {
                loginResponse.setUserId(0L);
            }
            if (loginResponse.getUsername() == null) {
                loginResponse.setUsername(loginRequest.getUsername());
            }
            if (loginResponse.getToken() == null) {
                loginResponse.setToken("");
            }
            
            // 确保管理员状态字段有值
            if (loginResponse.getAdministrators() == null) {
                // 如果是admin用户，默认设为管理员
                if ("admin".equals(loginResponse.getUsername())) {
                    loginResponse.setAdministrators("管理员");
                } else {
                    loginResponse.setAdministrators("普通用户");
                }
            }
            
            logger.info("登录成功: username={}, userId={}, isAdmin={}", 
                     loginResponse.getUsername(), 
                     loginResponse.getUserId(),
                     "管理员".equals(loginResponse.getAdministrators()));
                     
            return Result.success(loginResponse);
        } catch (Exception e) {
            logger.error("登录过程中发生异常:", e);
            return Result.error(500, "登录过程发生错误: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
        int result = userService.register(registerRequest);
        if (result == -1) {
            return Result.error(400, "Username already exists");
        } else if (result == -2) {
            return Result.error(400, "Email already exists");
        } else if (result == -3) {
            return Result.error(400, "Phone number already exists");
        } else if (result > 0) {
            return Result.success("Registration successful");
        } else {
            return Result.error(500, "Registration failed");
        }
    }

    @GetMapping("/info/{userId}")
    public Result<User> getUserInfo(@PathVariable Long userId) {
        User user = userService.getUserInfo(userId);
        if (user == null) {
            return Result.error(404, "User not found");
        }
        
        // 确保管理员状态正确
        if (user.getAdministrators() == null) {
            // 默认设置为普通用户
            user.setAdministrators("普通用户");
            
            // 如果是ID为1的用户，默认设为管理员
            if (userId == 1) {
                user.setAdministrators("管理员");
                // 保存更新
                userService.updateAdminStatus(userId, true);
            }
        }
        
        user.setPassword(null); // Don't return password
        return Result.success(user);
    }

    @GetMapping("/check/username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        return Result.success(exists);
    }

    @GetMapping("/check/email")
    public Result<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.checkEmailExists(email);
        return Result.success(exists);
    }

    @GetMapping("/check/phone")
    public Result<Boolean> checkPhone(@RequestParam String phone) {
        boolean exists = userService.checkPhoneExists(phone);
        return Result.success(exists);
    }
    
    /**
     * 创建一个默认的管理员账号，用于测试管理员功能
     * 仅在开发环境使用
     */
    @PostMapping("/create-admin")
    public Result<Map<String, Object>> createAdminAccount() {
        User admin = userService.createAdminAccount("admin", "admin123");
        if (admin == null) {
            return Result.error(500, "创建管理员账号失败");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("username", admin.getUsername());
        data.put("password", "admin123"); // 明文密码仅用于测试
        data.put("message", "管理员账号创建成功，请使用上述信息登录");
        
        return Result.success(data);
    }
    
    /**
     * 将用户设置为管理员
     */
    @PutMapping("/{userId}/set-admin")
    public Result<String> setUserAsAdmin(@PathVariable Long userId, @RequestParam Boolean isAdmin) {
        boolean success = userService.updateAdminStatus(userId, isAdmin);
        if (success) {
            return Result.success(isAdmin ? "已成功设置为管理员" : "已取消管理员权限");
        } else {
            return Result.error(500, "操作失败，请检查用户ID是否存在");
        }
    }

    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    public Result<List<User>> getUserList() {
        List<User> users = userService.getUserList(null, null, null);
        
        // 不返回密码
        users.forEach(user -> user.setPassword(null));
        
        return Result.success(users);
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public Result<String> deleteUser(@PathVariable Long userId) {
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
        boolean success = userService.batchDeleteUsers(userIds);
        if (success) {
            return Result.success("批量删除成功");
        } else {
            return Result.error(500, "批量删除失败");
        }
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{userId}")
    public Result<String> updateUser(@PathVariable Long userId, @RequestBody User user) {
        // 防止ID不一致
        user.setId(userId);
        
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success("用户信息更新成功");
        } else {
            return Result.error(500, "用户信息更新失败");
        }
    }

    /**
     * 测试API，用于检查用户数据是否能正确获取
     */
    @GetMapping("/test-list")
    public Result<Map<String, Object>> testUserList() {
        logger.info("调用用户列表测试API");
        
        try {
            List<User> users = userService.getUserList(null, null, null);
            
            // 不返回密码
            users.forEach(user -> user.setPassword(null));
            
            Map<String, Object> result = new HashMap<>();
            result.put("count", users.size());
            result.put("users", users);
            result.put("message", "数据库连接成功，用户查询正常");
            result.put("timestamp", System.currentTimeMillis());
            logger.info("测试API返回 {} 条用户记录", users.size());
            
            if (users.isEmpty()) {
                logger.warn("测试API未找到任何用户记录");
                result.put("warning", "未找到任何用户记录，请检查数据库中是否有数据");
            }
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("测试API发生错误: ", e);
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", e.getMessage());
            errorResult.put("timestamp", System.currentTimeMillis());
            return Result.error(500, "获取用户数据失败: " + e.getMessage());
        }
    }

    /**
     * 直接检查数据库连接和表结构
     */
    @GetMapping("/check-db")
    public Result<Map<String, Object>> checkDatabase() {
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


    /**
     * 获取用户收藏总数
     * GET /api/user/favorites/total
     */
    @GetMapping("/favorites/total")
    public Result getUserFavoritesTotal() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回0,实际应该从收藏表中统计
        // TODO: 实现收藏表后,从数据库查询真实数据
        data.put("total", 0);
        data.put("count", 0);
        return Result.success(data);
    }


    /**
     * 修改用户密码
     * PUT /api/user/{userId}/password
     */
    @PutMapping("/{userId}/password")
    public Result<String> updatePassword(@PathVariable Long userId, @RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");

        if (oldPassword == null || oldPassword.isEmpty()) {
            return Result.error(400, "当前密码不能为空");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error(400, "新密码不能为空");
        }

        if (newPassword.length() < 6) {
            return Result.error(400, "新密码长度不能小于6个字符");
        }

        try {
            // 验证旧密码并更新新密码
            boolean success = userService.updatePassword(userId, oldPassword, newPassword);

            if (success) {
                return Result.success("密码修改成功");
            } else {
                return Result.error(400, "当前密码错误");
            }
        } catch (Exception e) {
            logger.error("修改密码失败: userId={}", userId, e);
            return Result.error(500, "密码修改失败: " + e.getMessage());
        }
    }


} 