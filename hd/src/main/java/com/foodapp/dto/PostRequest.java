package com.foodapp.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 发布帖子请求DTO
 */
@Data
public class PostRequest {
    
    private Long userId; // 用户ID
    
    @NotBlank(message = "标题不能为空")
    @Size(min = 2, max = 100, message = "标题长度应在2-100个字符之间")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    @Size(min = 10, max = 2000, message = "内容长度应在10-2000个字符之间")
    private String content;
    
    private List<String> tags;
    
    private List<String> images;
} 