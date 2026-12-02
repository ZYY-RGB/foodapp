package com.foodapp.model;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;  // 0: inactive, 1: active
    private String administrators; // "管理员" 或 "普通用户"
    private String createTime;
    private String updateTime;
} 