package com.foodapp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 评论请求DTO
 */
@Data
public class CommentRequest {
    
    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 500, message = "评论长度应在1-500个字符之间")
    private String content;
    
    private Long parentId;
    
    private Long rootId;
} 