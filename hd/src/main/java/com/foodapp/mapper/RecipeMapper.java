package com.foodapp.mapper;

import com.foodapp.model.Recipe;
import com.foodapp.model.RecipeIngredient;
import com.foodapp.model.CookingStep;
import com.foodapp.model.NutritionInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface RecipeMapper {
    
    @Select("SELECT id, name, description, price, image_url as imageUrl, category, cook_time as cookTime, rating, status, " +
            "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime " +
            "FROM recipe WHERE id = #{id}")
    Recipe findById(Long id);
    
    @Select("SELECT ri.id, ri.recipe_id as recipeId, ri.ingredient_id as ingredientId, ri.amount, " +
            "i.name, i.category " +
            "FROM recipe_ingredient ri " +
            "JOIN ingredient i ON ri.ingredient_id = i.id " +
            "WHERE ri.recipe_id = #{recipeId}")
    List<RecipeIngredient> findIngredientsByRecipeId(Long recipeId);
    
    @Select("SELECT ri.id, ri.recipe_id as recipeId, ri.ingredient_id as ingredientId, ri.amount, " +
            "i.name, i.category " +
            "FROM recipe_ingredient ri " +
            "JOIN ingredient i ON ri.ingredient_id = i.id " +
            "WHERE ri.recipe_id = #{recipeId}")
    List<Map<String, Object>> findIngredientsMapByRecipeId(Long recipeId);
    
    @Select("SELECT id, recipe_id as recipeId, step_number as stepNumber, description " +
            "FROM cooking_step WHERE recipe_id = #{recipeId} ORDER BY step_number ASC")
    List<CookingStep> findCookingStepsByRecipeId(Long recipeId);
    
    @Select("SELECT id, recipe_id as recipeId, step_number as stepNumber, description " +
            "FROM cooking_step WHERE recipe_id = #{recipeId} ORDER BY step_number ASC")
    List<Map<String, Object>> findCookingStepsMapByRecipeId(Long recipeId);
    
    @Select("SELECT id, recipe_id as recipeId, name, value " +
            "FROM nutrition_info WHERE recipe_id = #{recipeId}")
    List<NutritionInfo> findNutritionInfoByRecipeId(Long recipeId);
    
    @Select("SELECT id, recipe_id as recipeId, name, value " +
            "FROM nutrition_info WHERE recipe_id = #{recipeId}")
    List<Map<String, Object>> findNutritionInfoMapByRecipeId(Long recipeId);
} 