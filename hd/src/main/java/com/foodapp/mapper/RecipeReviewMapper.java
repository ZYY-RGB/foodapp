package com.foodapp.mapper;

import com.foodapp.model.RecipeReview;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RecipeReviewMapper {
    
    /**
     * 插入评价
     */
    @Insert("INSERT INTO recipe_review (recipe_id, user_id, rating, comment, create_time, update_time) " +
            "VALUES (#{recipeId}, #{userId}, #{rating}, #{comment}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RecipeReview review);
    
    /**
     * 根据ID查询评价
     */
    @Select("SELECT r.*, u.username as userName, u.avatar as userAvatar " +
            "FROM recipe_review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.id = #{id}")
    RecipeReview findById(Long id);
    
    /**
     * 根据菜谱ID查询评价列表
     */
    @Select("SELECT r.*, u.username as userName, u.avatar as userAvatar " +
            "FROM recipe_review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.recipe_id = #{recipeId} " +
            "ORDER BY r.create_time DESC")
    List<RecipeReview> findByRecipeId(Long recipeId);
    
    /**
     * 根据用户ID查询评价列表
     */
    @Select("SELECT r.*, u.username as userName, u.avatar as userAvatar " +
            "FROM recipe_review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.user_id = #{userId} " +
            "ORDER BY r.create_time DESC")
    List<RecipeReview> findByUserId(Long userId);
    
    /**
     * 查询菜谱的平均评分
     */
    @Select("SELECT AVG(rating) FROM recipe_review WHERE recipe_id = #{recipeId}")
    Double getAverageRating(Long recipeId);
    
    /**
     * 查询菜谱的评价总数
     */
    @Select("SELECT COUNT(*) FROM recipe_review WHERE recipe_id = #{recipeId}")
    int getReviewCount(Long recipeId);
    
    /**
     * 检查用户是否已评价过该菜谱
     */
    @Select("SELECT COUNT(*) FROM recipe_review WHERE recipe_id = #{recipeId} AND user_id = #{userId}")
    int checkUserReviewed(@Param("recipeId") Long recipeId, @Param("userId") Long userId);
    
    /**
     * 更新评价
     */
    @Update("UPDATE recipe_review SET rating = #{rating}, comment = #{comment}, update_time = NOW() " +
            "WHERE id = #{id}")
    int update(RecipeReview review);
    
    /**
     * 删除评价
     */
    @Delete("DELETE FROM recipe_review WHERE id = #{id}")
    int deleteById(Long id);
    
    /**
     * 删除菜谱的所有评价
     */
    @Delete("DELETE FROM recipe_review WHERE recipe_id = #{recipeId}")
    int deleteByRecipeId(Long recipeId);
}
