package com.foodapp.dto;

import com.foodapp.model.CommunityComment;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子详情响应DTO
 */
@Data
public class PostDetailResponse {
    
    private Long id;
    
    private String title;
    
    private String content;
    
    private Long userId;
    
    private UserInfoDTO author;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private List<String> images;
    
    private List<String> tags;
    
    private List<CommentResponse> comments;
    
    private Boolean liked;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
} 