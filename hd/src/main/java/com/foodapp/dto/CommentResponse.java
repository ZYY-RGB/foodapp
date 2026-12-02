package com.foodapp.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论响应DTO
 */
@Data
public class CommentResponse {
    
    private Long id;
    
    private Long postId;
    
    private UserInfoDTO author;
    
    private String content;
    
    private Long parentId;
    
    private Long rootId;
    
    private Integer likeCount;
    
    private Boolean liked;
    
    private List<CommentResponse> children;
    
    private LocalDateTime createTime;
} 