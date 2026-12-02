package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.mapper.FoodMapper;
import com.foodapp.mapper.UserMapper;
import com.foodapp.model.Food;
import com.foodapp.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @Autowired
    private FoodMapper foodMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取今日访问量
     * GET /api/stats/today
     */
    @GetMapping("/today")
    public Result getTodayStats() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回模拟数据,实际应该从访问日志表中统计
        data.put("visits", 0);
        data.put("date", LocalDate.now().toString());
        return Result.success(data);
    }

    /**
     * 获取近7天用户活跃度
     * GET /api/stats/user-activity?days=7
     */
    @GetMapping("/user-activity")
    public Result getUserActivity(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> activityData = new ArrayList<>();
        
        // 获取所有用户
        List<User> users = userMapper.selectList(null);
        int totalUsers = users.size();
        
        // 生成近7天的日期
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d");
        
        // 使用固定的种子生成一致的数据模式
        Random random = new Random(42);
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("label", dateStr);
            dayData.put("date", date.toString());
            
            // 统计该日期的活跃用户数
            // 实际应该从用户活动日志表中统计
            // 这里使用基于日期的计算,使数据呈现合理的趋势
            double baseRatio = 0.4; // 基础活跃率40%
            double weekendBonus = (date.getDayOfWeek().getValue() >= 6) ? 0.15 : 0; // 周末加成
            double trendBonus = (days - i) * 0.02; // 越接近今天活跃度越高
            double randomFactor = (random.nextDouble() - 0.5) * 0.1; // 随机波动±5%
            
            double ratio = Math.min(0.8, Math.max(0.2, baseRatio + weekendBonus + trendBonus + randomFactor));
            int activeUsers = (int)(totalUsers * ratio);
            
            dayData.put("value", activeUsers);
            activityData.add(dayData);
        }
        
        return Result.success(activityData);
    }

    /**
     * 获取美食分类统计
     * GET /api/stats/category
     */
    @GetMapping("/category")
    public Result getCategoryStats() {
        // 获取所有美食
        List<Food> foods = foodMapper.findAll();
        
        // 按分类统计
        Map<String, Long> categoryCount = foods.stream()
            .collect(Collectors.groupingBy(
                food -> food.getCategory() != null ? food.getCategory() : "未分类",
                Collectors.counting()
            ));
        
        // 转换为列表格式
        List<Map<String, Object>> categoryData = categoryCount.entrySet().stream()
            .map(entry -> {
                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getKey());
                item.put("category", entry.getKey());
                item.put("count", entry.getValue());
                item.put("value", entry.getValue());
                return item;
            })
            .sorted((a, b) -> ((Long)b.get("count")).compareTo((Long)a.get("count")))
            .collect(Collectors.toList());
        
        return Result.success(categoryData);
    }

    /**
     * 获取系统访问统计
     * GET /api/system/stats/visits
     */
    @GetMapping("/visits")
    public Result getVisitsStats() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回模拟数据,实际应该从访问日志表中统计
        data.put("todayVisits", 0);
        data.put("totalVisits", 0);
        data.put("date", LocalDate.now().toString());
        return Result.success(data);
    }

    /**
     * 获取收藏总数
     * GET /api/favorites/count
     */
    @GetMapping("/favorites/count")
    public Result getFavoritesCount() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回0,实际应该从收藏表中统计
        data.put("count", 0);
        data.put("total", 0);
        return Result.success(data);
    }

    /**
     * 获取系统统计概览
     * GET /api/stats/overview
     */
    @GetMapping("/overview")
    public Result getStatsOverview() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计美食总数
        List<Food> foods = foodMapper.findAll();
        stats.put("foodCount", foods.size());
        
        // 统计用户总数
        List<User> users = userMapper.selectList(null);
        stats.put("userCount", users.size());
        
        // 今日访问量(暂时为0)
        stats.put("todayVisits", 0);
        
        // 总收藏数(暂时为0)
        stats.put("favoriteCount", 0);
        
        return Result.success(stats);
    }
}
