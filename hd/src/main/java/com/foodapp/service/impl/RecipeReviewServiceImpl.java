package com.foodapp.service.impl;

import com.foodapp.mapper.RecipeReviewMapper;
import com.foodapp.model.RecipeReview;
import com.foodapp.service.RecipeReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecipeReviewServiceImpl implements RecipeReviewService {
    
    private static final Logger logger = LoggerFactory.getLogger(RecipeReviewServiceImpl.class);
    
    @Autowired
    private RecipeReviewMapper reviewMapper;
    
    @Override
    public boolean submitReview(RecipeReview review) {
        try {
            // 验证评分范围
            if (review.getRating() < 1 || review.getRating() > 5) {
                logger.error("评分超出范围: {}", review.getRating());
                return false;
            }
            
            // 验证评论内容
            if (review.getComment() == null || review.getComment().trim().isEmpty()) {
                logger.error("评论内容为空");
                return false;
            }
            
            // 检查用户是否已评价过
            int count = reviewMapper.checkUserReviewed(review.getRecipeId(), review.getUserId());
            if (count > 0) {
                logger.warn("用户已评价过该菜谱: recipeId={}, userId={}", 
                    review.getRecipeId(), review.getUserId());
                return false;
            }
            
            int result = reviewMapper.insert(review);
            if (result > 0) {
                logger.info("评价提交成功: id={}, recipeId={}, userId={}, rating={}", 
                    review.getId(), review.getRecipeId(), review.getUserId(), review.getRating());
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("提交评价失败", e);
            return false;
        }
    }
    
    @Override
    public List<RecipeReview> getReviewsByRecipeId(Long recipeId) {
        try {
            return reviewMapper.findByRecipeId(recipeId);
        } catch (Exception e) {
            logger.error("获取菜谱评价列表失败: recipeId={}", recipeId, e);
            return null;
        }
    }
    
    @Override
    public List<RecipeReview> getReviewsByUserId(Long userId) {
        try {
            return reviewMapper.findByUserId(userId);
        } catch (Exception e) {
            logger.error("获取用户评价列表失败: userId={}", userId, e);
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getReviewStats(Long recipeId) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 获取平均评分
            Double avgRating = reviewMapper.getAverageRating(recipeId);
            stats.put("averageRating", avgRating != null ? avgRating : 0.0);
            
            // 获取评价总数
            int count = reviewMapper.getReviewCount(recipeId);
            stats.put("reviewCount", count);
            
            return stats;
        } catch (Exception e) {
            logger.error("获取评价统计失败: recipeId={}", recipeId, e);
            stats.put("averageRating", 0.0);
            stats.put("reviewCount", 0);
            return stats;
        }
    }
    
    @Override
    public boolean hasUserReviewed(Long recipeId, Long userId) {
        try {
            int count = reviewMapper.checkUserReviewed(recipeId, userId);
            return count > 0;
        } catch (Exception e) {
            logger.error("检查用户评价状态失败: recipeId={}, userId={}", recipeId, userId, e);
            return false;
        }
    }
    
    @Override
    public boolean updateReview(RecipeReview review) {
        try {
            // 验证评分范围
            if (review.getRating() < 1 || review.getRating() > 5) {
                logger.error("评分超出范围: {}", review.getRating());
                return false;
            }
            
            // 验证评论内容
            if (review.getComment() == null || review.getComment().trim().isEmpty()) {
                logger.error("评论内容为空");
                return false;
            }
            
            int result = reviewMapper.update(review);
            if (result > 0) {
                logger.info("评价更新成功: id={}", review.getId());
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("更新评价失败: id={}", review.getId(), e);
            return false;
        }
    }
    
    @Override
    public boolean deleteReview(Long id) {
        try {
            int result = reviewMapper.deleteById(id);
            if (result > 0) {
                logger.info("评价删除成功: id={}", id);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("删除评价失败: id={}", id, e);
            return false;
        }
    }
}
