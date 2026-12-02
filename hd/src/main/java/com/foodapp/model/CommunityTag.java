package com.foodapp.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区标签实体类
 */
@Data
@TableName("community_tag")
public class CommunityTag {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Integer useCount;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
} 