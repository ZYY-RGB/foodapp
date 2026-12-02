package com.foodapp.mapper;

import com.foodapp.model.RecommendedFood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecommendedFoodMapper {
    List<RecommendedFood> findAll();
    
    // 根据food_id删除推荐食品
    @Delete("DELETE FROM recommended_food WHERE food_id = #{foodId}")
    int deleteByFoodId(Long foodId);
    
    // 批量删除推荐食品
    @Delete("<script>DELETE FROM recommended_food WHERE food_id IN " +
            "<foreach item='foodId' collection='foodIds' open='(' separator=',' close=')'>" +
            "#{foodId}" +
            "</foreach></script>")
    int batchDeleteByFoodIds(@Param("foodIds") List<Long> foodIds);
} 