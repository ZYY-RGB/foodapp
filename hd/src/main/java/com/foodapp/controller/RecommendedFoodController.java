package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.model.RecommendedFood;
import com.foodapp.service.RecommendedFoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/recommended")
@CrossOrigin(origins = "*")
public class RecommendedFoodController {
    
    @Autowired
    private RecommendedFoodService recommendedFoodService;

    @GetMapping("/list")
    public Result<List<RecommendedFood>> list() {
        List<RecommendedFood> foods = recommendedFoodService.getAll();
        return Result.success(foods);
    }
    
    @DeleteMapping("/delete/{foodId}")
    public Result<String> deleteRecommendedFood(@PathVariable Long foodId) {
        try {
            // 调用服务层删除推荐食品
            boolean success = recommendedFoodService.deleteByFoodId(foodId);
            
            if (success) {
                return Result.success("推荐食品删除成功");
            } else {
                return Result.error(500, "删除失败: 食品ID不存在或删除操作失败");
            }
        } catch (Exception e) {
            return Result.error(500, "删除失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/batchDelete")
    public Result<String> batchDeleteRecommendedFoods(@RequestParam String ids) {
        try {
            // 解析ID字符串
            List<Long> foodIds = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
                
            // 调用服务层批量删除推荐食品
            boolean success = recommendedFoodService.batchDeleteByFoodIds(foodIds);
            
            if (success) {
                return Result.success("批量删除推荐食品成功");
            } else {
                return Result.error(500, "批量删除失败: ID列表为空或删除操作失败");
            }
        } catch (Exception e) {
            return Result.error(500, "批量删除失败: " + e.getMessage());
        }
    }
} 