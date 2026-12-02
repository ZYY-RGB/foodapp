package com.foodapp.service.impl;

import com.foodapp.mapper.FoodMapper;
import com.foodapp.mapper.RecipeMapper;
import com.foodapp.model.Food;
import com.foodapp.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodMapper foodMapper;
    
    @Autowired
    private RecipeMapper recipeMapper;

    @Override
    public List<Food> getAllFoods() {
        return foodMapper.findAll();
    }

    @Override
    public Food getFoodById(Long id) {
        return foodMapper.findById(id);
    }

    @Override
    public List<Food> getFoodsByCategory(String category) {
        return foodMapper.findByCategory(category);
    }
    
    @Override
    public boolean addFood(Food food) {
        if (food == null) {
            return false;
        }
        try {
            return foodMapper.insert(food) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateFood(Food food) {
        if (food == null || food.getId() == null) {
            return false;
        }
        try {
            return foodMapper.update(food) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteFood(Long id) {
        if (id == null) {
            return false;
        }
        try {
            return foodMapper.deleteById(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean batchDeleteFoods(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        try {
            return foodMapper.batchDelete(ids) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<Map<String, Object>> getRecipeIngredients(Long recipeId) {
        if (recipeId == null) {
            return new ArrayList<>();
        }
        try {
            return recipeMapper.findIngredientsMapByRecipeId(recipeId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getRecipeCookingSteps(Long recipeId) {
        if (recipeId == null) {
            return new ArrayList<>();
        }
        try {
            return recipeMapper.findCookingStepsMapByRecipeId(recipeId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getRecipeNutritionInfo(Long recipeId) {
        if (recipeId == null) {
            return new ArrayList<>();
        }
        try {
            return recipeMapper.findNutritionInfoMapByRecipeId(recipeId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
} 