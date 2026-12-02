package com.foodapp.dto;

import lombok.Data;

/**
 * 用户信息DTO
 */
@Data
public class UserInfoDTO {
    
    private Long id;
    
    private String username;
    
    private String avatar;
    
    private String email;
    
    private String phone;
    
    private Boolean administrator;
} 