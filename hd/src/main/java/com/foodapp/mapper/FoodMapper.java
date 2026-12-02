package com.foodapp.mapper;

import com.foodapp.model.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FoodMapper {
    
    @Select("SELECT id, name, description, price, image_url, category, cook_time, rating, status, DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime FROM food WHERE status = 1 ORDER BY create_time DESC")
    List<Food> findAll();
    
    @Select("SELECT id, name, description, price, image_url, category, cook_time, rating, status, DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime FROM food WHERE id = #{id} AND status = 1")
    Food findById(Long id);
    
    @Select("SELECT id, name, description, price, image_url, category, cook_time, rating, status, DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime FROM food WHERE category = #{category} AND status = 1 ORDER BY create_time DESC")
    List<Food> findByCategory(String category);
    
    // 新增食品
    @Insert("INSERT INTO food (name, description, price, image_url, category, cook_time, rating, status, create_time, update_time) VALUES (#{name}, #{description}, #{price}, #{image_url}, #{category}, #{cook_time}, #{rating}, #{status}, #{createTime}, #{updateTime})")
    int insert(Food food);
    
    // 更新食品
    @Update("UPDATE food SET name = #{name}, description = #{description}, price = #{price}, image_url = #{image_url}, category = #{category}, cook_time = #{cook_time}, rating = #{rating}, update_time = #{updateTime} WHERE id = #{id}")
    int update(Food food);
    
    // 软删除方法 - 更新状态为0
    @Update("UPDATE food SET status = 0 WHERE id = #{id}")
    int deleteById(Long id);
    
    // 批量软删除 - 更新状态为0
    @Update("<script>UPDATE food SET status = 0 WHERE id IN " +
            "<foreach item='id' collection='ids' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach></script>")
    int batchDelete(@Param("ids") List<Long> ids);
    
    // 查询所有食品记录（不过滤status）
    @Select("SELECT id, name, description, price, image_url, category, cook_time, rating, status, DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime FROM food")
    List<Food> findAllWithoutFilter();
    
    // 查询前10条记录
    @Select("SELECT id, name, description, price, image_url, category, cook_time, rating, status, DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime FROM food LIMIT 10")
    List<Food> findTop10();
} 