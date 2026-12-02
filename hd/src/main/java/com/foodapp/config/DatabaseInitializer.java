package com.foodapp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        logger.info("初始化数据库...");
        
        try {
            // 检查user表是否存在
            try {
                Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user", Integer.class);
                logger.info("user表中共有{}条记录", count);
                
                // 检查administrators字段是否存在
                try {
                    jdbcTemplate.queryForObject("SELECT administrators FROM user LIMIT 1", String.class);
                    logger.info("administrators字段已存在");
                } catch (Exception e) {
                    logger.warn("administrators字段不存在，尝试添加...");
                    
                    try {
                        // 添加administrators字段
                        jdbcTemplate.execute("ALTER TABLE user ADD COLUMN administrators VARCHAR(100) DEFAULT '普通用户' COMMENT '用户角色'");
                        logger.info("成功添加administrators字段");
                    } catch (Exception ex) {
                        logger.error("添加administrators字段失败: {}", ex.getMessage());
                    }
                }
                
                // 将ID为1的用户设置为管理员
                try {
                    int rows = jdbcTemplate.update("UPDATE user SET administrators = '管理员' WHERE id = 1");
                    if (rows > 0) {
                        logger.info("已将ID为1的用户设置为管理员");
                    }
                } catch (Exception e) {
                    logger.error("设置管理员失败: {}", e.getMessage());
                }
            } catch (Exception e) {
                logger.warn("user表不存在，尝试创建...");
                
                // 创建user表
                try {
                    jdbcTemplate.execute(
                        "CREATE TABLE IF NOT EXISTS `user` (" +
                        "  `id` bigint(20) NOT NULL AUTO_INCREMENT," +
                        "  `username` varchar(255) NOT NULL," +
                        "  `password` varchar(255) NOT NULL," +
                        "  `email` varchar(255) DEFAULT NULL," +
                        "  `phone` varchar(20) DEFAULT NULL," +
                        "  `avatar` varchar(255) DEFAULT NULL," +
                        "  `status` int(11) DEFAULT 1," +
                        "  `administrators` varchar(100) DEFAULT '普通用户'," +
                        "  `create_time` datetime DEFAULT NULL," +
                        "  `update_time` datetime DEFAULT NULL," +
                        "  PRIMARY KEY (`id`)," +
                        "  UNIQUE KEY `uq_username` (`username`)," +
                        "  UNIQUE KEY `uq_email` (`email`)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                    );
                    logger.info("成功创建user表");
                    
                    // 添加管理员用户
                    jdbcTemplate.execute(
                        "INSERT INTO `user` (`username`, `password`, `email`, `phone`, `avatar`, `status`, `administrators`, `create_time`, `update_time`) " +
                        "VALUES ('admin', '$2a$10$YloZAGQ1Lp8fPc.OKQkY5.0AKSjZP8H.FlMMuNJ6W/zGJYZOhwLw2', 'admin@foodapp.com', " +
                        "'13800138000', 'admin-avatar.png', 1, '管理员', NOW(), NOW())"
                    );
                    logger.info("成功添加管理员账号");
                } catch (Exception ex) {
                    logger.error("创建user表或添加管理员失败: {}", ex.getMessage());
                }
            }
        } catch (Exception e) {
            logger.error("数据库初始化过程中发生错误: {}", e.getMessage());
        }
    }
} 