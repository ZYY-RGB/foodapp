package com.foodapp.service;

import com.foodapp.model.Food;
import java.util.List;
import java.util.Map;

public interface FoodService {
    List<Food> getAllFoods();
    Food getFoodById(Long id);
    List<Food> getFoodsByCategory(String category);
    
    // 添加和更新方法
    boolean addFood(Food food);
    boolean updateFood(Food food);
    
    // 删除方法
    boolean deleteFood(Long id);
    boolean batchDeleteFoods(List<Long> ids);
    
    // 获取菜谱食材列表
    List<Map<String, Object>> getRecipeIngredients(Long recipeId);
    
    // 获取菜谱烹饪步骤
    List<Map<String, Object>> getRecipeCookingSteps(Long recipeId);
    
    // 获取菜谱营养信息
    List<Map<String, Object>> getRecipeNutritionInfo(Long recipeId);
} 