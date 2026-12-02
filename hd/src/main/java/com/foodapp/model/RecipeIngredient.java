package com.foodapp.model;

import lombok.Data;

/**
 * 菜谱食材关联实体类
 */
@Data
public class RecipeIngredient {
    private Long id;
    private Long recipeId;
    private Long ingredientId;
    private String amount;
    
    // 食材信息
    private String name;
    private String category;
} 