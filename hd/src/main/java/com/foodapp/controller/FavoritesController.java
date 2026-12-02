package com.foodapp.controller;

import com.foodapp.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoritesController {

    /**
     * 获取收藏总数
     * GET /api/favorites/count
     */
    @GetMapping("/count")
    public Result getFavoritesCount() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回0,实际应该从收藏表中统计
        // TODO: 实现收藏表后,从数据库查询真实数据
        data.put("count", 0);
        data.put("total", 0);
        return Result.success(data);
    }

    /**
     * 获取用户收藏总数
     * GET /api/user/favorites/total
     */
    @GetMapping("/user/total")
    public Result getUserFavoritesTotal() {
        Map<String, Object> data = new HashMap<>();
        // 这里暂时返回0,实际应该从收藏表中统计
        // TODO: 实现收藏表后,从数据库查询真实数据
        data.put("total", 0);
        data.put("count", 0);
        return Result.success(data);
    }
}
