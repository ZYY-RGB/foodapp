package com.foodapp.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社区帖子图片实体类
 */
@Data
@TableName("community_post_image")
public class CommunityPostImage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long postId;
    
    private String imageUrl;
    
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
} 