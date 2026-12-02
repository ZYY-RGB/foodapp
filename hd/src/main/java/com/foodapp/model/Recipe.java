package com.foodapp.model;

import lombok.Data;

/**
 * 菜谱实体类
 */
@Data
public class Recipe {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String imageUrl;
    private String category;
    private String cookTime;
    private Double rating;
    private Integer status;
    private String createTime;
    private String updateTime;
} 