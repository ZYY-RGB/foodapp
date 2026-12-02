package com.foodapp.service.impl;

import com.foodapp.mapper.RecommendedFoodMapper;
import com.foodapp.model.RecommendedFood;
import com.foodapp.service.RecommendedFoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendedFoodServiceImpl implements RecommendedFoodService {
    
    @Autowired
    private RecommendedFoodMapper recommendedFoodMapper;

    @Override
    public List<RecommendedFood> getAll() {
        return recommendedFoodMapper.findAll();
    }
    
    @Override
    public boolean deleteByFoodId(Long foodId) {
        if (foodId == null) {
            return false;
        }
        try {
            return recommendedFoodMapper.deleteByFoodId(foodId) >= 0; // 即使没有记录被删除也算成功
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean batchDeleteByFoodIds(List<Long> foodIds) {
        if (foodIds == null || foodIds.isEmpty()) {
            return false;
        }
        try {
            return recommendedFoodMapper.batchDeleteByFoodIds(foodIds) >= 0; // 即使没有记录被删除也算成功
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
} 