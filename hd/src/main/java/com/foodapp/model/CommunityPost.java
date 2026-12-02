package com.foodapp.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区帖子实体类
 */
@Data
@TableName("community_post")
public class CommunityPost {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String content;
    
    private Long userId;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private User author;
    
    @TableField(exist = false)
    private List<String> images;
    
    @TableField(exist = false)
    private List<String> tags;
    
    @TableField(exist = false)
    private List<CommunityComment> comments;
    
    @TableField(exist = false)
    private Boolean liked;
} 