package com.foodapp.model;

import lombok.Data;

/**
 * 营养信息实体类
 */
@Data
public class NutritionInfo {
    private Long id;
    private Long recipeId;
    private String name;
    private String value;
} 