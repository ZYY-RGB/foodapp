package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.model.Food;
import com.foodapp.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/food")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class FoodController {

    @Autowired
    private FoodService foodService;

    @GetMapping("/list")
    public List<Food> getAllFoods() {
        System.out.println("正在获取所有食品列表...");
        List<Food> foods = foodService.getAllFoods();
        System.out.println("获取到 " + foods.size() + " 条食品记录");
        
        if (foods.size() > 0) {
            Food firstItem = foods.get(0);
            System.out.println("第一条数据样例: " + firstItem);
            System.out.println("cook_time: " + firstItem.getCook_time());
            System.out.println("rating: " + firstItem.getRating());
        }
        
        return foods;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Food> getFoodById(@PathVariable Long id) {
        Food food = foodService.getFoodById(id);
        if (food != null) {
            return ResponseEntity.ok(food);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Food>> getFoodsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(foodService.getFoodsByCategory(category));
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFood(@PathVariable Long id) {
        try {
            // 调用服务层删除食品
            boolean success = foodService.deleteFood(id);
            
            if (success) {
                return ResponseEntity.ok("食品删除成功");
            } else {
                return ResponseEntity.badRequest().body("删除失败: 食品ID不存在或删除操作失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/batchDelete")
    public ResponseEntity<String> batchDeleteFoods(@RequestParam String ids) {
        try {
            // 解析ID字符串
            List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
                
            // 调用服务层批量删除食品
            boolean success = foodService.batchDeleteFoods(idList);
            
            if (success) {
                return ResponseEntity.ok("批量删除成功");
            } else {
                return ResponseEntity.badRequest().body("批量删除失败: ID列表为空或删除操作失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("批量删除失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/add")
    public ResponseEntity<?> addFood(@RequestBody Food food) {
        try {
            System.out.println("接收到添加美食请求: " + food);
            
            // 设置创建和更新时间
            String currentTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            food.setCreateTime(currentTime);
            food.setUpdateTime(currentTime);
            
            // 设置默认状态为1（正常）
            food.setStatus(1);
            
            // 调用服务层保存食品
            boolean success = foodService.addFood(food);
            
            if (success) {
                System.out.println("美食添加成功: " + food.getId());
                return ResponseEntity.ok(food);
            } else {
                return ResponseEntity.badRequest().body("添加失败: 服务层返回失败");
            }
        } catch (Exception e) {
            System.err.println("添加美食异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("添加失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/update")
    public ResponseEntity<?> updateFood(@RequestBody Food food) {
        try {
            System.out.println("接收到更新美食请求: " + food);
            
            // 检查ID是否存在
            if (food.getId() == null) {
                return ResponseEntity.badRequest().body("更新失败: 缺少ID");
            }
            
            // 设置更新时间
            String currentTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            food.setUpdateTime(currentTime);
            
            // 调用服务层更新食品
            boolean success = foodService.updateFood(food);
            
            if (success) {
                System.out.println("美食更新成功: " + food.getId());
                return ResponseEntity.ok(food);
            } else {
                return ResponseEntity.badRequest().body("更新失败: 服务层返回失败或ID不存在");
            }
        } catch (Exception e) {
            System.err.println("更新美食异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        }
    }

    @GetMapping("/test")
    public ResponseEntity<List<Food>> getTestFoods() {
        System.out.println("获取测试数据...");
        
        // 创建测试数据
        List<Food> testFoods = new java.util.ArrayList<>();
        
        // 添加第一条记录
        Food food1 = new Food();
        food1.setId(1L);
        food1.setName("红烧肉");
        food1.setDescription("经典家常菜，肥而不腻");
        food1.setPrice(new java.math.BigDecimal("38.00"));
        food1.setImage_url("/assets/下载.jpg");
        food1.setCategory("川菜");
        food1.setCook_time("10分钟");
        food1.setRating(new java.math.BigDecimal("4.5"));
        food1.setStatus(1);
        food1.setCreateTime("2023-05-20 08:28:14");
        food1.setUpdateTime("2023-05-20 11:18:36");
        testFoods.add(food1);
        
        // 添加第二条记录
        Food food2 = new Food();
        food2.setId(2L);
        food2.setName("清蒸鱼");
        food2.setDescription("新鲜活鱼，清淡爽口");
        food2.setPrice(new java.math.BigDecimal("58.00"));
        food2.setImage_url("/assets/下载1.jpg");
        food2.setCategory("粤菜");
        food2.setCook_time("15分钟");
        food2.setRating(new java.math.BigDecimal("4.2"));
        food2.setStatus(1);
        food2.setCreateTime("2023-05-19 15:30:22");
        food2.setUpdateTime("2023-05-20 10:12:45");
        testFoods.add(food2);
        
        // 添加第三条记录
        Food food3 = new Food();
        food3.setId(3L);
        food3.setName("宫保鸡丁");
        food3.setDescription("麻辣鲜香，口感丰富");
        food3.setPrice(new java.math.BigDecimal("32.00"));
        food3.setImage_url("/assets/下载2.jpg");
        food3.setCategory("川菜");
        food3.setCook_time("20分钟");
        food3.setRating(new java.math.BigDecimal("4.8"));
        food3.setStatus(1);
        food3.setCreateTime("2023-05-18 09:45:33");
        food3.setUpdateTime("2023-05-20 09:24:18");
        testFoods.add(food3);
        
        // 添加第四条记录
        Food food4 = new Food();
        food4.setId(4L);
        food4.setName("糖醋排骨");
        food4.setDescription("外酥里嫩，酸甜可口");
        food4.setPrice(new java.math.BigDecimal("46.00"));
        food4.setImage_url("/assets/下载.jpg");
        food4.setCategory("湘菜");
        food4.setCook_time("30分钟");
        food4.setRating(new java.math.BigDecimal("4.7"));
        food4.setStatus(1);
        food4.setCreateTime("2023-05-17 11:22:48");
        food4.setUpdateTime("2023-05-20 08:33:52");
        testFoods.add(food4);
        
        // 添加第五条记录
        Food food5 = new Food();
        food5.setId(5L);
        food5.setName("麻婆豆腐");
        food5.setDescription("麻辣鲜香，下饭神器");
        food5.setPrice(new java.math.BigDecimal("28.00"));
        food5.setImage_url("/assets/下载1.jpg");
        food5.setCategory("川菜");
        food5.setCook_time("12分钟");
        food5.setRating(new java.math.BigDecimal("4.6"));
        food5.setStatus(1);
        food5.setCreateTime("2023-05-16 14:18:36");
        food5.setUpdateTime("2023-05-20 07:45:20");
        testFoods.add(food5);
        
        System.out.println("返回 " + testFoods.size() + " 条测试数据");
        
        // 返回带CORS头的响应
        return ResponseEntity
            .ok()
            .header("Access-Control-Allow-Origin", "*")
            .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE")
            .header("Access-Control-Allow-Headers", "*")
            .body(testFoods);
    }
    
    // 添加一个简单的ping端点用于测试连接
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    // 添加一个调试端点用于检查数据库连接和MyBatis映射
    @GetMapping("/debug")
    public ResponseEntity<Object> debugInfo() {
        try {
            System.out.println("开始执行调试诊断...");
            
            // 诊断结果对象
            Map<String, Object> result = new HashMap<>();
            
            // 1. 检查数据库连接
            System.out.println("1. 检查数据库连接...");
            try {
                List<Food> testData = foodService.getAllFoods();
                result.put("databaseConnection", "成功");
                result.put("recordCount", testData != null ? testData.size() : 0);
                System.out.println("数据库连接成功，获取到 " + (testData != null ? testData.size() : 0) + " 条记录");
            } catch (Exception e) {
                System.err.println("数据库连接失败: " + e.getMessage());
                e.printStackTrace();
                result.put("databaseConnection", "失败");
                result.put("error", e.getMessage());
            }
            
            // 2. 检查映射问题 - 直接尝试获取一条记录并打印所有字段
            System.out.println("2. 检查字段映射...");
            try {
                List<Food> foods = foodService.getAllFoods();
                if (foods != null && !foods.isEmpty()) {
                    Food sampleFood = foods.get(0);
                    result.put("sampleRecord", sampleFood);
                    
                    // 打印所有字段
                    System.out.println("样例记录字段:");
                    System.out.println("  - id: " + sampleFood.getId());
                    System.out.println("  - name: " + sampleFood.getName());
                    System.out.println("  - description: " + sampleFood.getDescription());
                    System.out.println("  - price: " + sampleFood.getPrice());
                    System.out.println("  - image_url: " + sampleFood.getImage_url());
                    System.out.println("  - category: " + sampleFood.getCategory());
                    System.out.println("  - cook_time: " + sampleFood.getCook_time());
                    System.out.println("  - rating: " + sampleFood.getRating());
                    System.out.println("  - status: " + sampleFood.getStatus());
                    System.out.println("  - createTime: " + sampleFood.getCreateTime());
                    System.out.println("  - updateTime: " + sampleFood.getUpdateTime());
                } else {
                    result.put("sampleRecord", null);
                    System.out.println("没有找到样例记录");
                }
            } catch (Exception e) {
                System.err.println("获取样例记录失败: " + e.getMessage());
                e.printStackTrace();
                result.put("sampleRecordError", e.getMessage());
            }
            
            // 3. 获取测试数据进行比较
            System.out.println("3. 获取测试数据进行比较...");
            List<Food> testFoods = new ArrayList<>();
            Food testFood = new Food();
            testFood.setId(1L);
            testFood.setName("测试美食");
            testFood.setDescription("这是一条测试记录");
            testFood.setPrice(new java.math.BigDecimal("88.00"));
            testFood.setImage_url("/assets/test.jpg");
            testFood.setCategory("测试分类");
            testFood.setCook_time("5分钟");
            testFood.setRating(new java.math.BigDecimal("5.0"));
            testFood.setStatus(1);
            testFood.setCreateTime("2023-06-01 12:00:00");
            testFood.setUpdateTime("2023-06-01 12:00:00");
            testFoods.add(testFood);
            
            result.put("testRecord", testFood);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("调试诊断过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("调试失败: " + e.getMessage());
        }
    }

    // 添加一个诊断接口
    @GetMapping("/diagnose")
    public ResponseEntity<Map<String, Object>> diagnostics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 诊断信息
            result.put("serverTime", new java.util.Date().toString());
            result.put("javaVersion", System.getProperty("java.version"));
            
            // 检查数据库连接
            List<Food> foods = foodService.getAllFoods();
            result.put("dbConnection", "成功");
            result.put("recordCount", foods != null ? foods.size() : 0);
            
            if (foods != null && !foods.isEmpty()) {
                // 获取第一条记录的所有字段值
                Food sample = foods.get(0);
                Map<String, Object> sampleData = new HashMap<>();
                sampleData.put("id", sample.getId());
                sampleData.put("name", sample.getName());
                sampleData.put("description", sample.getDescription());
                sampleData.put("price", sample.getPrice());
                sampleData.put("image_url", sample.getImage_url());
                sampleData.put("category", sample.getCategory());
                sampleData.put("cook_time", sample.getCook_time());
                sampleData.put("rating", sample.getRating());
                sampleData.put("status", sample.getStatus());
                sampleData.put("createTime", sample.getCreateTime());
                sampleData.put("updateTime", sample.getUpdateTime());
                
                result.put("firstRecord", sampleData);
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getName());
            result.put("stackTrace", Arrays.toString(e.getStackTrace()));
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 获取菜谱的食材列表
     *
     * @param id 菜谱ID
     * @return 食材列表
     */
    @GetMapping("/recipe/{id}/ingredients")
    public List<Map<String, Object>> getRecipeIngredients(@PathVariable("id") Long id) {
        return foodService.getRecipeIngredients(id);
    }

    /**
     * 获取菜谱的烹饪步骤
     *
     * @param id 菜谱ID
     * @return 烹饪步骤列表
     */
    @GetMapping("/recipe/{id}/steps")
    public List<Map<String, Object>> getRecipeCookingSteps(@PathVariable("id") Long id) {
        return foodService.getRecipeCookingSteps(id);
    }

    /**
     * 获取菜谱的营养信息
     *
     * @param id 菜谱ID
     * @return 营养信息列表
     */
    @GetMapping("/recipe/{id}/nutrition")
    public List<Map<String, Object>> getRecipeNutritionInfo(@PathVariable("id") Long id) {
        return foodService.getRecipeNutritionInfo(id);
    }

    @GetMapping("/testdb")
    @CrossOrigin(origins = "*")
    public ResponseEntity<Map<String, Object>> testDatabaseConnection() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            System.out.println("===== 测试数据库连接和数据 =====");
            
            // 1. 获取所有食品数据
            List<Food> foods = foodService.getAllFoods();
            
            // 输出日志，便于排查问题
            System.out.println("食品记录数量: " + (foods != null ? foods.size() : 0));
            if (foods != null && !foods.isEmpty()) {
                System.out.println("第一条记录: " + foods.get(0));
            }
            
            result.put("totalRecords", foods != null ? foods.size() : 0);
            result.put("timestamp", new java.util.Date().toString());
            
            if (foods != null && !foods.isEmpty()) {
                // 2. 记录前3条数据的基础信息
                List<Map<String, Object>> sampleRecords = new ArrayList<>();
                int count = 0;
                for (Food food : foods) {
                    if (count++ >= 3) break;
                    
                    Map<String, Object> record = new HashMap<>();
                    record.put("id", food.getId());
                    record.put("name", food.getName());
                    record.put("category", food.getCategory());
                    record.put("status", food.getStatus());
                    
                    sampleRecords.add(record);
                }
                result.put("sampleRecords", sampleRecords);
                
                // 3. 记录数据库连接信息
                result.put("success", true);
                result.put("message", "数据库连接正常，成功获取数据");
            } else {
                result.put("success", false);
                result.put("message", "数据库连接成功，但未找到食品记录");
            }
            
            return ResponseEntity.ok()
                .header("Access-Control-Allow-Origin", "*")
                .header("Access-Control-Allow-Methods", "GET")
                .body(result);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "数据库连接或查询失败: " + e.getMessage());
            result.put("error", e.getClass().getName());
            
            return ResponseEntity.status(500)
                .header("Access-Control-Allow-Origin", "*")
                .header("Access-Control-Allow-Methods", "GET")
                .body(result);
        }
    }

    @GetMapping("/simplestatus")
    @CrossOrigin(origins = "*")
    public ResponseEntity<Object> getSimpleStatus() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "ok");
        result.put("serverTime", new java.util.Date().toString());
        result.put("message", "后端服务正常运行");
        
        try {
            // 尝试检查数据库
            List<Food> foods = foodService.getAllFoods();
            result.put("dbConnected", true);
            result.put("recordCount", foods != null ? foods.size() : 0);
            
            if (foods != null && foods.size() > 0) {
                result.put("firstRecordName", foods.get(0).getName());
                result.put("firstRecordId", foods.get(0).getId());
            }
        } catch (Exception e) {
            result.put("dbConnected", false);
            result.put("error", e.getMessage());
            System.err.println("数据库连接检查失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return ResponseEntity.ok()
            .header("Access-Control-Allow-Origin", "*")
            .header("Access-Control-Allow-Methods", "GET")
            .header("Access-Control-Allow-Headers", "*")
            .body(result);
    }
    
    /**
     * 获取美食分类统计
     * GET /api/food/category/stats
     */
    @GetMapping("/category/stats")
    @CrossOrigin(origins = "*")
    public Result getCategoryStats() {
        try {
            List<Food> foods = foodService.getAllFoods();
            
            // 按分类统计
            Map<String, Long> categoryCount = new HashMap<>();
            for (Food food : foods) {
                String category = food.getCategory() != null ? food.getCategory() : "未分类";
                categoryCount.put(category, categoryCount.getOrDefault(category, 0L) + 1);
            }
            
            // 转换为列表格式
            List<Map<String, Object>> categoryData = new ArrayList<>();
            for (Map.Entry<String, Long> entry : categoryCount.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", entry.getKey());
                item.put("category", entry.getKey());
                item.put("count", entry.getValue());
                item.put("value", entry.getValue());
                categoryData.add(item);
            }
            
            // 按数量降序排序
            categoryData.sort((a, b) -> ((Long)b.get("count")).compareTo((Long)a.get("count")));
            
            return Result.success(categoryData);
        } catch (Exception e) {
            System.err.println("获取分类统计失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(500, "获取分类统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 切换美食状态（上架/下架）
     * PUT /api/food/toggleStatus/{id}
     */
    @PutMapping("/toggleStatus/{id}")
    public ResponseEntity<?> toggleFoodStatus(@PathVariable Long id) {
        try {
            System.out.println("接收到切换状态请求，美食ID: " + id);
            
            // 获取当前美食信息
            Food food = foodService.getFoodById(id);
            if (food == null) {
                return ResponseEntity.badRequest().body("美食不存在");
            }
            
            // 切换状态：1变0，0变1
            int newStatus = food.getStatus() == 1 ? 0 : 1;
            food.setStatus(newStatus);
            
            // 更新时间
            String currentTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            food.setUpdateTime(currentTime);
            
            // 更新到数据库
            boolean success = foodService.updateFood(food);
            
            if (success) {
                System.out.println("状态切换成功: " + food.getId() + " -> " + (newStatus == 1 ? "上架" : "下架"));
                Map<String, Object> result = new HashMap<>();
                result.put("id", food.getId());
                result.put("status", newStatus);
                result.put("message", newStatus == 1 ? "已上架" : "已下架");
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body("状态切换失败");
            }
        } catch (Exception e) {
            System.err.println("切换状态异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("状态切换失败: " + e.getMessage());
        }
    }
} 