package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.model.Recipe;
import com.foodapp.model.RecipeReview;
import com.foodapp.mapper.RecipeMapper;
import com.foodapp.service.FoodService;
import com.foodapp.service.RecipeReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipe")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class RecipeController {

    @Autowired
    private FoodService foodService;
    
    @Autowired
    private RecipeReviewService reviewService;
    
    @Autowired
    private RecipeMapper recipeMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有菜谱列表
     * GET /api/recipe/list
     */
    @GetMapping("/list")
    public ResponseEntity<List<Recipe>> getAllRecipes() {
        try {
            String sql = "SELECT id, name, description, price, image_url as imageUrl, category, " +
                        "cook_time as cookTime, rating, status, " +
                        "DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') as createTime, " +
                        "DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') as updateTime " +
                        "FROM recipe ORDER BY create_time DESC";
            
            List<Recipe> recipes = jdbcTemplate.query(sql, (rs, rowNum) -> {
                Recipe recipe = new Recipe();
                recipe.setId(rs.getLong("id"));
                recipe.setName(rs.getString("name"));
                recipe.setDescription(rs.getString("description"));
                recipe.setPrice(rs.getDouble("price"));
                recipe.setImageUrl(rs.getString("imageUrl"));
                recipe.setCategory(rs.getString("category"));
                recipe.setCookTime(rs.getString("cookTime"));
                recipe.setRating(rs.getDouble("rating"));
                recipe.setStatus(rs.getInt("status"));
                recipe.setCreateTime(rs.getString("createTime"));
                recipe.setUpdateTime(rs.getString("updateTime"));
                return recipe;
            });
            
            return ResponseEntity.ok(recipes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 根据ID获取菜谱
     * GET /api/recipe/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        try {
            Recipe recipe = recipeMapper.findById(id);
            if (recipe != null) {
                return ResponseEntity.ok(recipe);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * 添加菜谱
     * POST /api/recipe/add
     */
    @PostMapping("/add")
    public ResponseEntity<?> addRecipe(@RequestBody Recipe recipe) {
        try {
            System.out.println("接收到添加菜谱请求: " + recipe);
            
            String sql = "INSERT INTO recipe (name, description, price, image_url, category, cook_time, rating, status, create_time, update_time) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
            
            jdbcTemplate.update(sql,
                recipe.getName(),
                recipe.getDescription(),
                recipe.getPrice() != null ? recipe.getPrice() : 0.0,
                recipe.getImageUrl(),
                recipe.getCategory(),
                recipe.getCookTime(),
                recipe.getRating() != null ? recipe.getRating() : 0.0,
                recipe.getStatus() != null ? recipe.getStatus() : 1
            );
            
            System.out.println("菜谱添加成功");
            return ResponseEntity.ok(recipe);
        } catch (Exception e) {
            System.err.println("添加菜谱异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("添加失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新菜谱
     * POST /api/recipe/update
     */
    @PostMapping("/update")
    public ResponseEntity<?> updateRecipe(@RequestBody Recipe recipe) {
        try {
            System.out.println("接收到更新菜谱请求: " + recipe);
            
            if (recipe.getId() == null) {
                return ResponseEntity.badRequest().body("更新失败: 缺少ID");
            }
            
            String sql = "UPDATE recipe SET name = ?, description = ?, price = ?, image_url = ?, " +
                        "category = ?, cook_time = ?, rating = ?, status = ?, update_time = NOW() " +
                        "WHERE id = ?";
            
            int rows = jdbcTemplate.update(sql,
                recipe.getName(),
                recipe.getDescription(),
                recipe.getPrice(),
                recipe.getImageUrl(),
                recipe.getCategory(),
                recipe.getCookTime(),
                recipe.getRating(),
                recipe.getStatus(),
                recipe.getId()
            );
            
            if (rows > 0) {
                System.out.println("菜谱更新成功: " + recipe.getId());
                return ResponseEntity.ok(recipe);
            } else {
                return ResponseEntity.badRequest().body("更新失败: 菜谱不存在");
            }
        } catch (Exception e) {
            System.err.println("更新菜谱异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除菜谱
     * DELETE /api/recipe/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteRecipe(@PathVariable Long id) {
        try {
            String sql = "DELETE FROM recipe WHERE id = ?";
            int rows = jdbcTemplate.update(sql, id);
            
            if (rows > 0) {
                return ResponseEntity.ok("菜谱删除成功");
            } else {
                return ResponseEntity.badRequest().body("删除失败: 菜谱不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量删除菜谱
     * DELETE /api/recipe/batchDelete
     */
    @DeleteMapping("/batchDelete")
    public ResponseEntity<String> batchDeleteRecipes(@RequestParam String ids) {
        try {
            String[] idArray = ids.split(",");
            String sql = "DELETE FROM recipe WHERE id IN (" + String.join(",", idArray) + ")";
            int rows = jdbcTemplate.update(sql);
            
            if (rows > 0) {
                return ResponseEntity.ok("批量删除成功");
            } else {
                return ResponseEntity.badRequest().body("批量删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("批量删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 切换菜谱状态（上架/下架）
     * PUT /api/recipe/toggleStatus/{id}
     */
    @PutMapping("/toggleStatus/{id}")
    public ResponseEntity<?> toggleRecipeStatus(@PathVariable Long id) {
        try {
            System.out.println("接收到切换状态请求，菜谱ID: " + id);
            
            // 获取当前状态
            String querySql = "SELECT status FROM recipe WHERE id = ?";
            Integer currentStatus = jdbcTemplate.queryForObject(querySql, Integer.class, id);
            
            if (currentStatus == null) {
                return ResponseEntity.badRequest().body("菜谱不存在");
            }
            
            // 切换状态
            int newStatus = currentStatus == 1 ? 0 : 1;
            String updateSql = "UPDATE recipe SET status = ?, update_time = NOW() WHERE id = ?";
            int rows = jdbcTemplate.update(updateSql, newStatus, id);
            
            if (rows > 0) {
                System.out.println("状态切换成功: " + id + " -> " + (newStatus == 1 ? "上架" : "下架"));
                return ResponseEntity.ok(Map.of(
                    "id", id,
                    "status", newStatus,
                    "message", newStatus == 1 ? "已上架" : "已下架"
                ));
            } else {
                return ResponseEntity.badRequest().body("状态切换失败");
            }
        } catch (Exception e) {
            System.err.println("切换状态异常: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("状态切换失败: " + e.getMessage());
        }
    }

    /**
     * 获取菜谱的食材列表
     *
     * @param id 菜谱ID
     * @return 食材列表
     */
    @GetMapping("/{id}/ingredients")
    public List<Map<String, Object>> getRecipeIngredients(@PathVariable("id") Long id) {
        System.out.println("获取菜谱食材，菜谱ID: " + id);
        List<Map<String, Object>> ingredients = foodService.getRecipeIngredients(id);
        System.out.println("返回食材数量: " + ingredients.size());
        return ingredients;
    }

    /**
     * 获取菜谱的烹饪步骤
     *
     * @param id 菜谱ID
     * @return 烹饪步骤列表
     */
    @GetMapping("/{id}/steps")
    public List<Map<String, Object>> getRecipeCookingSteps(@PathVariable("id") Long id) {
        System.out.println("获取菜谱步骤，菜谱ID: " + id);
        List<Map<String, Object>> steps = foodService.getRecipeCookingSteps(id);
        System.out.println("返回步骤数量: " + steps.size());
        return steps;
    }

    /**
     * 获取菜谱的营养信息
     *
     * @param id 菜谱ID
     * @return 营养信息列表
     */
    @GetMapping("/{id}/nutrition")
    public List<Map<String, Object>> getRecipeNutritionInfo(@PathVariable("id") Long id) {
        System.out.println("获取菜谱营养信息，菜谱ID: " + id);
        List<Map<String, Object>> nutrition = foodService.getRecipeNutritionInfo(id);
        System.out.println("返回营养信息数量: " + nutrition.size());
        return nutrition;
    }


    /**
     * 提交菜谱评价
     * POST /api/recipe/{id}/reviews
     */
    @PostMapping("/{id}/reviews")
    public Result submitReview(@PathVariable("id") Long id, @RequestBody Map<String, Object> reviewData) {
        try {
            Long userId = Long.valueOf(reviewData.get("userId").toString());
            Integer rating = Integer.valueOf(reviewData.get("rating").toString());
            String comment = reviewData.get("comment").toString();
            
            if (rating < 1 || rating > 5) {
                return Result.error(400, "评分必须在1-5之间");
            }
            
            if (comment == null || comment.trim().isEmpty()) {
                return Result.error(400, "评论内容不能为空");
            }
            
            // 检查用户是否已评价过
            if (reviewService.hasUserReviewed(id, userId)) {
                return Result.error(400, "您已经评价过该菜谱了");
            }
            
            // 创建评价对象
            RecipeReview review = new RecipeReview();
            review.setRecipeId(id);
            review.setUserId(userId);
            review.setRating(rating);
            review.setComment(comment);
            
            // 保存评价
            boolean success = reviewService.submitReview(review);
            
            if (success) {
                return Result.success("评价提交成功");
            } else {
                return Result.error(500, "评价提交失败");
            }
        } catch (Exception e) {
            return Result.error(500, "评价提交失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取菜谱评价列表
     * GET /api/recipe/{id}/reviews
     */
    @GetMapping("/{id}/reviews")
    public Result getReviews(@PathVariable("id") Long id) {
        try {
            List<RecipeReview> reviews = reviewService.getReviewsByRecipeId(id);
            return Result.success(reviews);
        } catch (Exception e) {
            return Result.error(500, "获取评价失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取菜谱评价统计
     * GET /api/recipe/{id}/reviews/stats
     */
    @GetMapping("/{id}/reviews/stats")
    public Result getReviewStats(@PathVariable("id") Long id) {
        try {
            Map<String, Object> stats = reviewService.getReviewStats(id);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(500, "获取评价统计失败: " + e.getMessage());
        }
    }

} 