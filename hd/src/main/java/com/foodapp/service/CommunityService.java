package com.foodapp.service;

import com.foodapp.dto.*;
import com.foodapp.model.CommunityTag;

import java.util.List;
import java.util.Map;

/**
 * 社区服务接口
 */
public interface CommunityService {
    
    /**
     * 发布帖子
     * @param userId 用户ID
     * @param request 帖子请求
     * @return 帖子ID
     */
    Long createPost(Long userId, PostRequest request);
    
    /**
     * 更新帖子
     * @param userId 用户ID
     * @param postId 帖子ID
     * @param request 帖子请求
     * @return 是否成功
     */
    boolean updatePost(Long userId, Long postId, PostRequest request);
    
    /**
     * 删除帖子
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean deletePost(Long userId, Long postId);
    
    /**
     * 分页查询帖子列表
     * @param userId 当前用户ID
     * @param page 页码
     * @param pageSize 每页大小
     * @param filter 过滤条件
     * @return 分页结果
     */
    PageResult<PostListResponse> getPostList(Long userId, int page, int pageSize, String filter);
    
    /**
     * 查询帖子详情
     * @param userId 当前用户ID
     * @param postId 帖子ID
     * @return 帖子详情
     */
    PostDetailResponse getPostDetail(Long userId, Long postId);
    
    /**
     * 发表评论
     * @param userId 用户ID
     * @param postId 帖子ID
     * @param request 评论请求
     * @return 评论ID
     */
    Long createComment(Long userId, Long postId, CommentRequest request);
    
    /**
     * 删除评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 是否成功
     */
    boolean deleteComment(Long userId, Long commentId);
    
    /**
     * 点赞/取消点赞帖子
     * @param userId 用户ID
     * @param postId 帖子ID
     * @param liked 是否点赞
     * @return 是否成功
     */
    boolean likePost(Long userId, Long postId, boolean liked);
    
    /**
     * 点赞/取消点赞评论
     * @param userId 用户ID
     * @param commentId 评论ID
     * @param liked 是否点赞
     * @return 是否成功
     */
    boolean likeComment(Long userId, Long commentId, boolean liked);
    
    /**
     * 获取热门标签
     * @param limit 限制数量
     * @return 标签列表
     */
    List<String> getHotTags(int limit);
    
    /**
     * 管理端获取帖子列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @param tag 标签
     * @param status 状态
     * @return 分页结果
     */
    PageResult<PostListResponse> getAdminPostList(int page, int pageSize, String keyword, String tag, String status);
    
    /**
     * 更新帖子状态
     * @param postId 帖子ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updatePostStatus(Long postId, Integer status);
    
    /**
     * 永久删除帖子
     * @param postId 帖子ID
     * @return 是否成功
     */
    boolean deletePostPermanently(Long postId);
    
    /**
     * 管理端获取评论列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @param postId 帖子ID
     * @param status 状态
     * @return 分页结果
     */
    PageResult<CommentResponse> getAdminCommentList(int page, int pageSize, String keyword, Long postId, String status);
    
    /**
     * 获取指定帖子的评论列表
     * @param postId 帖子ID
     * @return 评论列表
     */
    List<CommentResponse> getPostComments(Long postId);
    
    /**
     * 更新评论状态
     * @param commentId 评论ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateCommentStatus(Long commentId, Integer status);
    
    /**
     * 永久删除评论
     * @param commentId 评论ID
     * @return 是否成功
     */
    boolean deleteCommentPermanently(Long commentId);
    
    /**
     * 获取标签列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @param status 状态
     * @return 分页结果
     */
    PageResult<CommunityTag> getTagList(int page, int pageSize, String keyword, String status);
    
    /**
     * 创建标签
     * @param name 标签名称
     * @return 标签ID
     */
    Long createTag(String name);
    
    /**
     * 更新标签状态
     * @param tagId 标签ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateTagStatus(Long tagId, Integer status);
    
    /**
     * 删除标签
     * @param tagId 标签ID
     * @return 是否成功
     */
    boolean deleteTag(Long tagId);
    
    /**
     * 获取社区统计数据
     * @return 统计数据
     */
    Map<String, Object> getCommunityStatistics();
} 