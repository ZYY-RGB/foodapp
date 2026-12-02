package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.dto.*;
import com.foodapp.service.CommunityService;
import com.foodapp.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区控制器
 */
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {
    
    private final CommunityService communityService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 从认证对象中获取用户名，然后获取用户ID
        String username = authentication.getName();
        // 这里需要根据实际情况获取用户ID，暂时使用模拟数据
        return 1L; // 模拟返回ID为1的用户
    }
    
    /**
     * 发布帖子
     */
    @PostMapping("/posts")
    public Result<?> createPost(@Valid @RequestBody PostRequest request) {
        try {
            // 优先从请求体中获取userId,如果没有则使用getCurrentUserId()
            Long userId = request.getUserId();
            if (userId == null) {
                userId = getCurrentUserId();
            }
            
            Long postId = communityService.createPost(userId, request);
            
            Map<String, Object> data = new HashMap<>();
            data.put("postId", postId);
            
            return Result.success("发布成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "发布失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新帖子
     */
    @PutMapping("/posts/{postId}")
    public Result<?> updatePost(@PathVariable Long postId, @Valid @RequestBody PostRequest request) {
        Long userId = getCurrentUserId();
        boolean success = communityService.updatePost(userId, postId, request);
        
        if (success) {
            return Result.success("更新成功", null);
        } else {
            return Result.error(403, "更新失败，您没有权限修改此帖子");
        }
    }
    
    /**
     * 删除帖子
     */
    @DeleteMapping("/posts/{postId}")
    public Result<?> deletePost(@PathVariable Long postId) {
        Long userId = getCurrentUserId();
        boolean success = communityService.deletePost(userId, postId);
        
        if (success) {
            return Result.success("删除成功", null);
        } else {
            return Result.error(403, "删除失败，您没有权限删除此帖子");
        }
    }
    
    /**
     * 分页查询帖子列表
     */
    @GetMapping("/posts")
    public Result<PageResult<PostListResponse>> getPostList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "all") String filter) {
        
        Long userId = getCurrentUserId();
        PageResult<PostListResponse> result = communityService.getPostList(userId, page, pageSize, filter);
        
        return Result.success(result);
    }
    
    /**
     * 查询帖子详情
     */
    @GetMapping("/posts/{postId}")
    public Result<PostDetailResponse> getPostDetail(@PathVariable Long postId) {
        Long userId = getCurrentUserId();
        PostDetailResponse post = communityService.getPostDetail(userId, postId);
        
        if (post != null) {
            return Result.success(post);
        } else {
            return Result.error(404, "帖子不存在");
        }
    }
    
    /**
     * 发表评论
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<?> createComment(@PathVariable Long postId, @Valid @RequestBody CommentRequest request) {
        Long userId = getCurrentUserId();
        Long commentId = communityService.createComment(userId, postId, request);
        
        if (commentId != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("commentId", commentId);
            
            return Result.success("评论成功", data);
        } else {
            return Result.error(404, "评论失败，帖子不存在");
        }
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{commentId}")
    public Result<?> deleteComment(@PathVariable Long commentId) {
        Long userId = getCurrentUserId();
        boolean success = communityService.deleteComment(userId, commentId);
        
        if (success) {
            return Result.success("删除成功", null);
        } else {
            return Result.error(403, "删除失败，您没有权限删除此评论");
        }
    }
    
    /**
     * 点赞/取消点赞帖子
     */
    @PostMapping("/posts/{postId}/like")
    public Result<?> likePost(@PathVariable Long postId, @RequestBody Map<String, Boolean> request) {
        Boolean liked = request.getOrDefault("liked", false);
        Long userId = getCurrentUserId();
        
        boolean success = communityService.likePost(userId, postId, liked);
        
        if (success) {
            return Result.success(liked ? "点赞成功" : "已取消点赞", null);
        } else {
            return Result.error(400, "操作失败");
        }
    }
    
    /**
     * 点赞/取消点赞评论
     */
    @PostMapping("/comments/{commentId}/like")
    public Result<?> likeComment(@PathVariable Long commentId, @RequestBody Map<String, Boolean> request) {
        Boolean liked = request.getOrDefault("liked", false);
        Long userId = getCurrentUserId();
        
        boolean success = communityService.likeComment(userId, commentId, liked);
        
        if (success) {
            return Result.success(liked ? "点赞成功" : "已取消点赞", null);
        } else {
            return Result.error(400, "操作失败");
        }
    }
    
    /**
     * 获取热门标签
     */
    @GetMapping("/tags/hot")
    public Result<List<String>> getHotTags(@RequestParam(defaultValue = "10") int limit) {
        List<String> tags = communityService.getHotTags(limit);
        return Result.success(tags);
    }
} 