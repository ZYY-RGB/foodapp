package com.foodapp.controller;

import com.foodapp.common.Result;
import com.foodapp.dto.*;
import com.foodapp.model.*;
import com.foodapp.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区管理控制器
 * 用于后台管理社区内容
 */
@RestController
@RequestMapping("/api/admin/community")
@RequiredArgsConstructor
public class AdminCommunityController {
    
    private final CommunityService communityService;
    
    /**
     * 获取帖子列表（管理员视角）
     */
    @GetMapping("/posts")
    public Result<PageResult<PostListResponse>> getPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "all") String status) {
        
        // 管理员视角下查询所有帖子
        PageResult<PostListResponse> result = communityService.getAdminPostList(page, pageSize, keyword, tag, status);
        return Result.success(result);
    }
    
    /**
     * 获取指定帖子的评论列表
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<List<CommentResponse>> getPostComments(@PathVariable Long postId) {
        try {
            List<CommentResponse> comments = communityService.getPostComments(postId);
            return Result.success(comments);
        } catch (Exception e) {
            return Result.error(500, "获取评论失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改帖子状态（删除/恢复）
     */
    @PutMapping("/posts/{postId}/status")
    public Result<?> updatePostStatus(
            @PathVariable Long postId,
            @RequestParam Integer status) {
        
        boolean success = communityService.updatePostStatus(postId, status);
        
        if (success) {
            return Result.success(status == 1 ? "帖子已恢复" : "帖子已删除", null);
        } else {
            return Result.error(404, "操作失败，帖子不存在");
        }
    }
    
    /**
     * 删除帖子（物理删除）
     */
    @DeleteMapping("/posts/{postId}")
    public Result<?> deletePost(@PathVariable Long postId) {
        boolean success = communityService.deletePostPermanently(postId);
        
        if (success) {
            return Result.success("帖子已永久删除", null);
        } else {
            return Result.error(404, "删除失败，帖子不存在");
        }
    }
    
    /**
     * 获取评论列表（管理员视角）
     */
    @GetMapping("/comments")
    public Result<PageResult<CommentResponse>> getComments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long postId,
            @RequestParam(defaultValue = "all") String status) {
        
        PageResult<CommentResponse> result = communityService.getAdminCommentList(page, pageSize, keyword, postId, status);
        return Result.success(result);
    }
    
    /**
     * 修改评论状态（删除/恢复）
     */
    @PutMapping("/comments/{commentId}/status")
    public Result<?> updateCommentStatus(
            @PathVariable Long commentId,
            @RequestParam Integer status) {
        
        boolean success = communityService.updateCommentStatus(commentId, status);
        
        if (success) {
            return Result.success(status == 1 ? "评论已恢复" : "评论已删除", null);
        } else {
            return Result.error(404, "操作失败，评论不存在");
        }
    }
    
    /**
     * 删除评论（物理删除）
     */
    @DeleteMapping("/comments/{commentId}")
    public Result<?> deleteComment(@PathVariable Long commentId) {
        boolean success = communityService.deleteCommentPermanently(commentId);
        
        if (success) {
            return Result.success("评论已永久删除", null);
        } else {
            return Result.error(404, "删除失败，评论不存在");
        }
    }
    
    /**
     * 获取标签列表
     */
    @GetMapping("/tags")
    public Result<PageResult<CommunityTag>> getTags(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "all") String status) {
        
        PageResult<CommunityTag> result = communityService.getTagList(page, pageSize, keyword, status);
        return Result.success(result);
    }
    
    /**
     * 添加新标签
     */
    @PostMapping("/tags")
    public Result<?> addTag(@RequestBody Map<String, String> request) {
        String tagName = request.get("name");
        if (tagName == null || tagName.trim().isEmpty()) {
            return Result.error(400, "标签名称不能为空");
        }
        
        Long tagId = communityService.createTag(tagName);
        
        if (tagId != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("tagId", tagId);
            return Result.success("标签创建成功", data);
        } else {
            return Result.error(400, "标签已存在或创建失败");
        }
    }
    
    /**
     * 修改标签状态（启用/禁用）
     */
    @PutMapping("/tags/{tagId}/status")
    public Result<?> updateTagStatus(
            @PathVariable Long tagId,
            @RequestParam Integer status) {
        
        boolean success = communityService.updateTagStatus(tagId, status);
        
        if (success) {
            return Result.success(status == 1 ? "标签已启用" : "标签已禁用", null);
        } else {
            return Result.error(404, "操作失败，标签不存在");
        }
    }
    
    /**
     * 删除标签
     */
    @DeleteMapping("/tags/{tagId}")
    public Result<?> deleteTag(@PathVariable Long tagId) {
        boolean success = communityService.deleteTag(tagId);
        
        if (success) {
            return Result.success("标签已删除", null);
        } else {
            return Result.error(404, "删除失败，标签不存在或已被使用");
        }
    }
    
    /**
     * 获取社区统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = communityService.getCommunityStatistics();
        return Result.success(statistics);
    }
} 