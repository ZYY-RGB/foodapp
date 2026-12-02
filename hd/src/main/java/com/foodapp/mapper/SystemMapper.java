package com.foodapp.mapper;

import com.foodapp.model.SystemConfig;
import com.foodapp.model.SystemLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 系统管理数据访问层
 */
@Mapper
public interface SystemMapper {
    
    /**
     * 根据分类查询系统配置
     */
    List<SystemConfig> selectConfigsByCategory(@Param("category") String category);
    
    /**
     * 根据配置键查询配置
     */
    SystemConfig selectConfigByKey(@Param("configKey") String configKey);
    
    /**
     * 更新系统配置
     */
    int updateConfig(SystemConfig config);
    
    /**
     * 插入系统配置
     */
    int insertConfig(SystemConfig config);
    
    /**
     * 查询系统日志
     */
    List<SystemLog> selectLogs(@Param("level") String level, 
                              @Param("module") String module, 
                              @Param("limit") Integer limit);
    
    /**
     * 插入系统日志
     */
    int insertLog(SystemLog log);
    
    /**
     * 统计用户总数
     */
    @Select("SELECT COUNT(*) FROM user")
    int countUsers();
    
    /**
     * 统计活跃用户数
     */
    @Select("SELECT COUNT(*) FROM user WHERE status = 1")
    int countActiveUsers();
    
    /**
     * 统计帖子总数
     */
    @Select("SELECT COUNT(*) FROM community_post WHERE status = 1")
    int countPosts();
    
    /**
     * 统计菜谱总数
     */
    @Select("SELECT COUNT(*) FROM recipe WHERE status = 1")
    int countRecipes();
    
    /**
     * 统计美食总数
     */
    @Select("SELECT COUNT(*) FROM food WHERE status = 1")
    int countFoods();
    
    /**
     * 统计日志总数
     */
    @Select("SELECT COUNT(*) FROM system_log")
    int countLogs();
    
    /**
     * 清理过期日志
     */
    @Update("DELETE FROM system_log WHERE create_time < DATE_SUB(NOW(), INTERVAL 30 DAY)")
    int cleanExpiredLogs();
}
