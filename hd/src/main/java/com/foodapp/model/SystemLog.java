package com.foodapp.model;

import lombok.Data;
import java.util.Date;

/**
 * 系统日志实体类
 */
@Data
public class SystemLog {
    private Long id;
    private String level;
    private String message;
    private String module;
    private String operation;
    private String userId;
    private String username;
    private String ipAddress;
    private String userAgent;
    private Integer status;
    private Date createTime;
}
