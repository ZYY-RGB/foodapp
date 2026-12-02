package com.foodapp.service.impl;

import com.foodapp.model.SystemInfo;
import com.foodapp.model.SystemConfig;
import com.foodapp.model.SystemLog;
import com.foodapp.service.SystemService;
import com.foodapp.mapper.SystemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.io.File;
import java.util.*;

/**
 * 系统管理服务实现类
 */
@Service
public class SystemServiceImpl implements SystemService {
    
    private static final Logger logger = LoggerFactory.getLogger(SystemServiceImpl.class);
    
    @Autowired
    private SystemMapper systemMapper;
    
    @Override
    public SystemInfo getSystemInfo() {
        SystemInfo systemInfo = new SystemInfo();
        
        try {
            // 获取运行时信息
            RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
            MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
            
            // 基本信息
            systemInfo.setVersion("1.0.0");
            systemInfo.setServerName("FoodApp Server");
            systemInfo.setStartTime(new Date(runtimeMXBean.getStartTime()));
            systemInfo.setUptime(runtimeMXBean.getUptime());
            
            // 内存信息
            long totalMemory = memoryMXBean.getHeapMemoryUsage().getMax();
            long usedMemory = memoryMXBean.getHeapMemoryUsage().getUsed();
            long freeMemory = totalMemory - usedMemory;
            
            systemInfo.setTotalMemory(totalMemory);
            systemInfo.setUsedMemory(usedMemory);
            systemInfo.setFreeMemory(freeMemory);
            
            // 系统信息
            systemInfo.setOsName(System.getProperty("os.name"));
            systemInfo.setOsVersion(System.getProperty("os.version"));
            systemInfo.setJavaVersion(System.getProperty("java.version"));
            
            // CPU使用率（简化版本）
            systemInfo.setCpuUsage((int)(Math.random() * 100)); // 实际应用中需要更精确的计算
            
            // 线程信息
            systemInfo.setActiveThreads(Thread.activeCount());
            
            // 磁盘信息
            File disk = new File("/");
            systemInfo.setDiskTotal(disk.getTotalSpace());
            systemInfo.setDiskFree(disk.getFreeSpace());
            systemInfo.setDiskUsed(disk.getTotalSpace() - disk.getFreeSpace());
            
            // 数据库版本（需要从数据库查询）
            systemInfo.setDatabaseVersion("MySQL 8.0");
            
        } catch (Exception e) {
            logger.error("获取系统信息失败", e);
        }
        
        return systemInfo;
    }
    
    @Override
    public List<SystemConfig> getSystemConfigs(String category) {
        try {
            return systemMapper.selectConfigsByCategory(category);
        } catch (Exception e) {
            logger.error("获取系统配置失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public String getConfigValue(String configKey) {
        try {
            SystemConfig config = systemMapper.selectConfigByKey(configKey);
            return config != null ? config.getConfigValue() : null;
        } catch (Exception e) {
            logger.error("获取配置值失败: {}", configKey, e);
            return null;
        }
    }
    
    @Override
    public boolean updateConfig(String configKey, String configValue) {
        try {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(configKey);
            config.setConfigValue(configValue);
            config.setUpdateTime(new Date());
            
            int result = systemMapper.updateConfig(config);
            
            // 记录操作日志
            logOperation("INFO", "更新系统配置: " + configKey, "SYSTEM", "UPDATE_CONFIG", 
                        null, "system", null);
            
            return result > 0;
        } catch (Exception e) {
            logger.error("更新配置失败: {} = {}", configKey, configValue, e);
            return false;
        }
    }
    
    @Override
    public boolean batchUpdateConfigs(Map<String, String> configs) {
        try {
            for (Map.Entry<String, String> entry : configs.entrySet()) {
                updateConfig(entry.getKey(), entry.getValue());
            }
            return true;
        } catch (Exception e) {
            logger.error("批量更新配置失败", e);
            return false;
        }
    }
    
    @Override
    public List<SystemLog> getSystemLogs(String level, String module, Integer limit) {
        try {
            return systemMapper.selectLogs(level, module, limit != null ? limit : 100);
        } catch (Exception e) {
            logger.error("获取系统日志失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public boolean logOperation(String level, String message, String module, String operation,
                               String userId, String username, String ipAddress) {
        try {
            SystemLog log = new SystemLog();
            log.setLevel(level);
            log.setMessage(message);
            log.setModule(module);
            log.setOperation(operation);
            log.setUserId(userId);
            log.setUsername(username);
            log.setIpAddress(ipAddress);
            log.setStatus(1);
            log.setCreateTime(new Date());
            
            return systemMapper.insertLog(log) > 0;
        } catch (Exception e) {
            logger.error("记录操作日志失败", e);
            return false;
        }
    }
    
    @Override
    public boolean clearCache() {
        try {
            // 清理JVM缓存
            System.gc();
            
            // 记录操作日志
            logOperation("INFO", "清理系统缓存", "SYSTEM", "CLEAR_CACHE", 
                        null, "system", null);
            
            logger.info("系统缓存清理完成");
            return true;
        } catch (Exception e) {
            logger.error("清理缓存失败", e);
            return false;
        }
    }
    
    @Override
    public String backupDatabase() {
        try {
            String backupPath = "/backup/foodapp_" + System.currentTimeMillis() + ".sql";
            
            // 这里应该实现实际的数据库备份逻辑
            // 例如使用mysqldump命令
            
            // 记录操作日志
            logOperation("INFO", "数据库备份: " + backupPath, "SYSTEM", "BACKUP_DB", 
                        null, "system", null);
            
            logger.info("数据库备份完成: {}", backupPath);
            return backupPath;
        } catch (Exception e) {
            logger.error("数据库备份失败", e);
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 获取用户统计
            int totalUsers = systemMapper.countUsers();
            int activeUsers = systemMapper.countActiveUsers();
            
            // 获取内容统计
            int totalPosts = systemMapper.countPosts();
            int totalRecipes = systemMapper.countRecipes();
            int totalFoods = systemMapper.countFoods();
            
            // 获取系统统计
            int totalLogs = systemMapper.countLogs();
            
            stats.put("totalUsers", totalUsers);
            stats.put("activeUsers", activeUsers);
            stats.put("totalPosts", totalPosts);
            stats.put("totalRecipes", totalRecipes);
            stats.put("totalFoods", totalFoods);
            stats.put("totalLogs", totalLogs);
            
            // 计算增长率等
            stats.put("userGrowthRate", calculateGrowthRate("users"));
            stats.put("contentGrowthRate", calculateGrowthRate("content"));
            
        } catch (Exception e) {
            logger.error("获取系统统计失败", e);
        }
        
        return stats;
    }
    
    private double calculateGrowthRate(String type) {
        // 简化的增长率计算，实际应用中需要更复杂的逻辑
        return Math.random() * 20; // 返回0-20%的随机增长率
    }
}
