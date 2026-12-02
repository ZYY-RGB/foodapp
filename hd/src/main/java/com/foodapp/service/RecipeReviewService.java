package com.foodapp.service;

import com.foodapp.model.RecipeReview;

import java.util.List;
import java.util.Map;

public interface RecipeReviewService {
    
    /**
     * 提交评价
     * @param review 评价信息
     * @return 是否成功
     */
    boolean submitReview(RecipeReview review);
    
    /**
     * 获取菜谱的评价列表
     * @param recipeId 菜谱ID
     * @return 评价列表
     */
    List<RecipeReview> getReviewsByRecipeId(Long recipeId);
    
    /**
     * 获取用户的评价列表
     * @param userId 用户ID
     * @return 评价列表
     */
    List<RecipeReview> getReviewsByUserId(Long userId);
    
    /**
     * 获取菜谱的评价统计信息
     * @param recipeId 菜谱ID
     * @return 统计信息(平均分、评价数)
     */
    Map<String, Object> getReviewStats(Long recipeId);
    
    /**
     * 检查用户是否已评价过该菜谱
     * @param recipeId 菜谱ID
     * @param userId 用户ID
     * @return 是否已评价
     */
    boolean hasUserReviewed(Long recipeId, Long userId);
    
    /**
     * 更新评价
     * @param review 评价信息
     * @return 是否成功
     */
    boolean updateReview(RecipeReview review);
    
    /**
     * 删除评价
     * @param id 评价ID
     * @return 是否成功
     */
    boolean deleteReview(Long id);
}
