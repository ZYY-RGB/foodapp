package com.foodapp.model;

import lombok.Data;
import java.util.Date;

/**
 * 系统配置实体类
 */
@Data
public class SystemConfig {
    private Long id;
    private String configKey;
    private String configValue;
    private String description;
    private String category;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
