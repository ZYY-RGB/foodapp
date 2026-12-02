package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.model.SystemInfo;
import com.foodapp.model.SystemConfig;
import com.foodapp.model.SystemLog;
import com.foodapp.service.SystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class SystemController {

    private static final Logger logger = LoggerFactory.getLogger(SystemController.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private SystemService systemService;

    /**
     * 初始化数据库，执行SQL脚本
     */
    @PostMapping("/init-db")
    public Result<Map<String, Object>> initDatabase() {
        logger.info("开始初始化数据库");
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查administrators列是否存在
            boolean adminColumnExists = false;
            try {
                jdbcTemplate.queryForObject("SELECT administrators FROM user LIMIT 1", String.class);
                adminColumnExists = true;
                result.put("adminColumnExists", true);
            } catch (Exception e) {
                logger.warn("查询administrators列失败: {}", e.getMessage());
                result.put("adminColumnExists", false);
            }
            
            // 如果列不存在，尝试添加
            if (!adminColumnExists) {
                try {
                    // 直接添加列，不使用IF NOT EXISTS语法
                    jdbcTemplate.execute("ALTER TABLE user ADD COLUMN administrators VARCHAR(100) DEFAULT '普通用户' COMMENT '用户角色'");
                    result.put("addColumn", true);
                } catch (Exception e) {
                    logger.warn("添加administrators列失败: {}", e.getMessage());
                    result.put("addColumn", false);
                    result.put("addColumnError", e.getMessage());
                }
            }
            
            // 将ID为1的用户设为管理员
            try {
                int rows = jdbcTemplate.update("UPDATE user SET administrators = '管理员' WHERE id = 1");
                result.put("updateAdmin", rows > 0);
                result.put("updatedRows", rows);
            } catch (Exception e) {
                logger.warn("更新管理员失败: {}", e.getMessage());
                result.put("updateAdmin", false);
                result.put("updateAdminError", e.getMessage());
            }
            
            // 如果没有用户，添加测试用户
            try {
                Integer countResult = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user", Integer.class);
                int count = countResult != null ? countResult : 0;
                result.put("userCount", count);
                
                if (count == 0) {
                    // 添加管理员用户
                    jdbcTemplate.execute("INSERT INTO user (username, password, email, phone, avatar, status, administrators, create_time, update_time) " +
                                         "VALUES ('admin', '$2a$10$YloZAGQ1Lp8fPc.OKQkY5.0AKSjZP8H.FlMMuNJ6W/zGJYZOhwLw2', 'admin@foodapp.com', " +
                                         "'13800138000', 'admin-avatar.png', 1, '管理员', NOW(), NOW())");
                    
                    // 添加普通用户
                    jdbcTemplate.execute("INSERT INTO user (username, password, email, phone, avatar, status, administrators, create_time, update_time) " +
                                         "VALUES ('user1', '$2a$10$YloZAGQ1Lp8fPc.OKQkY5.0AKSjZP8H.FlMMuNJ6W/zGJYZOhwLw2', 'user1@example.com', " +
                                         "'13800138001', 'default-avatar.png', 1, '普通用户', NOW(), NOW())");
                    
                    result.put("addedUsers", true);
                }
            } catch (Exception e) {
                logger.warn("添加测试用户失败: {}", e.getMessage());
                result.put("addedUsers", false);
                result.put("addUsersError", e.getMessage());
            }
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("初始化数据库失败: ", e);
            result.put("error", e.getMessage());
            return Result.error(500, "初始化数据库失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    public Result<SystemInfo> getSystemInfo() {
        logger.info("获取系统信息");
        try {
            SystemInfo systemInfo = systemService.getSystemInfo();
            return Result.success(systemInfo);
        } catch (Exception e) {
            logger.error("获取系统信息失败", e);
            return Result.error(500, "获取系统信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统配置列表
     */
    @GetMapping("/configs")
    public Result<List<SystemConfig>> getSystemConfigs(@RequestParam(required = false) String category) {
        logger.info("获取系统配置列表, category: {}", category);
        try {
            List<SystemConfig> configs = systemService.getSystemConfigs(category);
            return Result.success(configs);
        } catch (Exception e) {
            logger.error("获取系统配置失败", e);
            return Result.error(500, "获取系统配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单个配置值
     */
    @GetMapping("/config/{configKey}")
    public Result<String> getConfigValue(@PathVariable String configKey) {
        logger.info("获取配置值: {}", configKey);
        try {
            String configValue = systemService.getConfigValue(configKey);
            if (configValue != null) {
                return Result.success(configValue);
            } else {
                return Result.error(404, "配置不存在");
            }
        } catch (Exception e) {
            logger.error("获取配置值失败: {}", configKey, e);
            return Result.error(500, "获取配置值失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新系统配置
     */
    @PutMapping("/config")
    public Result<String> updateConfig(@RequestParam String configKey, 
                                     @RequestParam String configValue,
                                     HttpServletRequest request) {
        logger.info("更新系统配置: {} = {}", configKey, configValue);
        try {
            boolean success = systemService.updateConfig(configKey, configValue);
            
            // 记录操作日志
            systemService.logOperation("INFO", "更新系统配置: " + configKey, "SYSTEM", 
                                     "UPDATE_CONFIG", null, "admin", getClientIP(request));
            
            if (success) {
                return Result.success("配置更新成功");
            } else {
                return Result.error(500, "配置更新失败");
            }
        } catch (Exception e) {
            logger.error("更新配置失败: {} = {}", configKey, configValue, e);
            return Result.error(500, "更新配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量更新系统配置
     */
    @PutMapping("/configs/batch")
    public Result<String> batchUpdateConfigs(@RequestBody Map<String, String> configs,
                                           HttpServletRequest request) {
        logger.info("批量更新系统配置: {}", configs.keySet());
        try {
            boolean success = systemService.batchUpdateConfigs(configs);
            
            // 记录操作日志
            systemService.logOperation("INFO", "批量更新系统配置", "SYSTEM", 
                                     "BATCH_UPDATE_CONFIG", null, "admin", getClientIP(request));
            
            if (success) {
                return Result.success("批量配置更新成功");
            } else {
                return Result.error(500, "批量配置更新失败");
            }
        } catch (Exception e) {
            logger.error("批量更新配置失败", e);
            return Result.error(500, "批量更新配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统日志
     */
    @GetMapping("/logs")
    public Result<List<SystemLog>> getSystemLogs(@RequestParam(required = false) String level,
                                               @RequestParam(required = false) String module,
                                               @RequestParam(required = false) Integer limit) {
        logger.info("获取系统日志: level={}, module={}, limit={}", level, module, limit);
        try {
            List<SystemLog> logs = systemService.getSystemLogs(level, module, limit);
            return Result.success(logs);
        } catch (Exception e) {
            logger.error("获取系统日志失败", e);
            return Result.error(500, "获取系统日志失败: " + e.getMessage());
        }
    }
    
    /**
     * 清理系统缓存
     */
    @PostMapping("/cache/clear")
    public Result<String> clearCache(HttpServletRequest request) {
        logger.info("清理系统缓存");
        try {
            boolean success = systemService.clearCache();
            
            // 记录操作日志
            systemService.logOperation("INFO", "清理系统缓存", "SYSTEM", 
                                     "CLEAR_CACHE", null, "admin", getClientIP(request));
            
            if (success) {
                return Result.success("缓存清理成功");
            } else {
                return Result.error(500, "缓存清理失败");
            }
        } catch (Exception e) {
            logger.error("清理缓存失败", e);
            return Result.error(500, "清理缓存失败: " + e.getMessage());
        }
    }
    
    /**
     * 数据库备份
     */
    @PostMapping("/database/backup")
    public Result<String> backupDatabase(HttpServletRequest request) {
        logger.info("执行数据库备份");
        try {
            String backupPath = systemService.backupDatabase();
            
            // 记录操作日志
            systemService.logOperation("INFO", "数据库备份", "SYSTEM", 
                                     "BACKUP_DATABASE", null, "admin", getClientIP(request));
            
            if (backupPath != null) {
                return Result.success("数据库备份成功，备份文件: " + backupPath);
            } else {
                return Result.error(500, "数据库备份失败");
            }
        } catch (Exception e) {
            logger.error("数据库备份失败", e);
            return Result.error(500, "数据库备份失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取系统统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getSystemStatistics() {
        logger.info("获取系统统计信息");
        try {
            Map<String, Object> statistics = systemService.getSystemStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            logger.error("获取系统统计信息失败", e);
            return Result.error(500, "获取系统统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 系统健康检查
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> healthCheck() {
        logger.info("系统健康检查");
        Map<String, Object> health = new HashMap<>();
        
        try {
            // 检查数据库连接
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            health.put("database", "UP");
            
            // 检查内存使用
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            
            double memoryUsage = (double) usedMemory / maxMemory * 100;
            health.put("memory", memoryUsage < 80 ? "UP" : "WARNING");
            health.put("memoryUsage", String.format("%.2f%%", memoryUsage));
            
            // 检查磁盘空间
            java.io.File disk = new java.io.File("/");
            long totalSpace = disk.getTotalSpace();
            long freeSpace = disk.getFreeSpace();
            double diskUsage = (double) (totalSpace - freeSpace) / totalSpace * 100;
            
            health.put("disk", diskUsage < 90 ? "UP" : "WARNING");
            health.put("diskUsage", String.format("%.2f%%", diskUsage));
            
            // 整体状态
            boolean allUp = "UP".equals(health.get("database")) && 
                           "UP".equals(health.get("memory")) && 
                           "UP".equals(health.get("disk"));
            health.put("status", allUp ? "UP" : "WARNING");
            
            return Result.success(health);
        } catch (Exception e) {
            logger.error("系统健康检查失败", e);
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            return Result.error(500, "系统健康检查失败");
        }
    }
    
    /**
     * 获取系统访问统计
     * GET /api/system/stats/visits
     */
    @GetMapping("/stats/visits")
    public Result getVisitsStats() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回模拟数据,实际应该从访问日志表中统计
        data.put("todayVisits", 0);
        data.put("totalVisits", 0);
        data.put("date", java.time.LocalDate.now().toString());
        return Result.success(data);
    }
    
    /**
     * 获取系统活跃度统计
     * GET /api/system/stats/activity
     */
    @GetMapping("/stats/activity")
    public Result getActivityStats() {
        // 这里暂时返回空数组,实际应该从活动日志表中统计
        return Result.success(new java.util.ArrayList<>());
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty() && !"unknown".equalsIgnoreCase(xRealIP)) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }
} 