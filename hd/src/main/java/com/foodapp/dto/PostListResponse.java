package com.foodapp.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子列表响应DTO
 */
@Data
public class PostListResponse {
    
    private Long id;
    
    private String title;
    
    private String content;
    
    private UserInfoDTO author;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private List<String> images;
    
    private List<String> tags;
    
    private Boolean liked;
    
    private LocalDateTime createTime;
} 