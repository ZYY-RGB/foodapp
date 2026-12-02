package com.foodapp.service;

import com.foodapp.model.SystemInfo;
import com.foodapp.model.SystemConfig;
import com.foodapp.model.SystemLog;
import java.util.List;
import java.util.Map;

/**
 * 系统管理服务接口
 */
public interface SystemService {
    
    /**
     * 获取系统信息
     * @return 系统信息
     */
    SystemInfo getSystemInfo();
    
    /**
     * 获取系统配置列表
     * @param category 配置分类
     * @return 配置列表
     */
    List<SystemConfig> getSystemConfigs(String category);
    
    /**
     * 获取系统配置
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 更新系统配置
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 操作是否成功
     */
    boolean updateConfig(String configKey, String configValue);
    
    /**
     * 批量更新系统配置
     * @param configs 配置映射
     * @return 操作是否成功
     */
    boolean batchUpdateConfigs(Map<String, String> configs);
    
    /**
     * 获取系统日志
     * @param level 日志级别
     * @param module 模块名称
     * @param limit 限制条数
     * @return 日志列表
     */
    List<SystemLog> getSystemLogs(String level, String module, Integer limit);
    
    /**
     * 记录系统日志
     * @param level 日志级别
     * @param message 日志消息
     * @param module 模块名称
     * @param operation 操作类型
     * @param userId 用户ID
     * @param username 用户名
     * @param ipAddress IP地址
     * @return 操作是否成功
     */
    boolean logOperation(String level, String message, String module, String operation, 
                        String userId, String username, String ipAddress);
    
    /**
     * 清理系统缓存
     * @return 操作是否成功
     */
    boolean clearCache();
    
    /**
     * 数据库备份
     * @return 备份文件路径
     */
    String backupDatabase();
    
    /**
     * 获取系统统计信息
     * @return 统计信息
     */
    Map<String, Object> getSystemStatistics();
}
