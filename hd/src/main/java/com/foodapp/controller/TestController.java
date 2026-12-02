package com.foodapp.controller;

import com.foodapp.model.Food;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class TestController {

    @Autowired
    private DataSource dataSource;

    @GetMapping("/hello")
    public Map<String, Object> hello() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Hello from backend!");
        result.put("status", "success");
        result.put("timestamp", System.currentTimeMillis());
        
        System.out.println("TestController: hello endpoint called");
        return result;
    }
    
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> result = new HashMap<>();
        result.put("server", "Spring Boot");
        result.put("version", "2.x");
        result.put("java", System.getProperty("java.version"));
        result.put("os", System.getProperty("os.name"));
        result.put("timestamp", System.currentTimeMillis());
        
        System.out.println("TestController: info endpoint called");
        return result;
    }
    
    @PostMapping("/echo")
    public Map<String, Object> echo(@RequestBody(required = false) Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        result.put("received", data);
        result.put("timestamp", System.currentTimeMillis());
        
        System.out.println("TestController: echo endpoint called with data: " + data);
        return result;
    }
    
    @GetMapping("/foods")
    public List<Food> getTestFoods() {
        System.out.println("TestController: 返回测试食品数据");
        
        // 创建测试数据
        List<Food> foods = new ArrayList<>();
        
        // 添加第一条记录
        Food food1 = new Food();
        food1.setId(101L);
        food1.setName("测试红烧肉");
        food1.setDescription("这是测试数据: 经典家常菜，肥而不腻");
        food1.setPrice(new BigDecimal("38.00"));
        food1.setImage_url("/assets/下载.jpg");
        food1.setCategory("川菜");
        food1.setCook_time("10分钟");
        food1.setRating(new BigDecimal("4.5"));
        food1.setStatus(1);
        food1.setCreateTime("2023-05-20 08:28:14");
        food1.setUpdateTime("2023-05-20 11:18:36");
        foods.add(food1);
        
        // 添加第二条记录
        Food food2 = new Food();
        food2.setId(102L);
        food2.setName("测试清蒸鱼");
        food2.setDescription("这是测试数据: 新鲜活鱼，清淡爽口");
        food2.setPrice(new BigDecimal("58.00"));
        food2.setImage_url("/assets/下载1.jpg");
        food2.setCategory("粤菜");
        food2.setCook_time("15分钟");
        food2.setRating(new BigDecimal("4.2"));
        food2.setStatus(1);
        food2.setCreateTime("2023-05-19 15:30:22");
        food2.setUpdateTime("2023-05-20 10:12:45");
        foods.add(food2);
        
        System.out.println("测试控制器返回 " + foods.size() + " 条食品数据");
        return foods;
    }

    @GetMapping("/db-check")
    public Map<String, Object> checkDatabaseConnection() {
        Map<String, Object> result = new HashMap<>();
        result.put("timestamp", System.currentTimeMillis());
        
        try {
            // 直接使用注入的数据源
            if (dataSource != null) {
                try (Connection conn = dataSource.getConnection()) {
                    boolean valid = conn.isValid(3);
                    result.put("connection", valid ? "成功" : "无效连接");
                    
                    // 获取数据库信息
                    DatabaseMetaData metaData = conn.getMetaData();
                    result.put("dbName", metaData.getDatabaseProductName());
                    result.put("dbVersion", metaData.getDatabaseProductVersion());
                    result.put("driver", metaData.getDriverName());
                    result.put("url", metaData.getURL());
                    
                    // 测试执行查询
                    try (Statement stmt = conn.createStatement()) {
                        boolean foodTableExists = false;
                        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM food")) {
                            if (rs.next()) {
                                int count = rs.getInt(1);
                                result.put("foodTableCount", count);
                                foodTableExists = true;
                            }
                        } catch (Exception e) {
                            result.put("foodTableError", e.getMessage());
                        }
                        
                        if (!foodTableExists) {
                            // 检查food表是否存在
                            try (ResultSet tables = metaData.getTables(null, null, "food", null)) {
                                result.put("foodTableExists", tables.next());
                            }
                        }
                    }
                }
            } else {
                result.put("connection", "数据源为null");
            }
        } catch (Exception e) {
            result.put("error", e.getMessage());
            result.put("stackTrace", e.getStackTrace()[0].toString());
            System.err.println("数据库连接检查失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("数据库连接测试结果: " + result);
        return result;
    }
} 