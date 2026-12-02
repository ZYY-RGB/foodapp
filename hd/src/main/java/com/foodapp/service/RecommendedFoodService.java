package com.foodapp.service;

import com.foodapp.model.RecommendedFood;

import java.util.List;

public interface RecommendedFoodService {
    List<RecommendedFood> getAll();
    
    // 添加删除方法
    boolean deleteByFoodId(Long foodId);
    boolean batchDeleteByFoodIds(List<Long> foodIds);
} 