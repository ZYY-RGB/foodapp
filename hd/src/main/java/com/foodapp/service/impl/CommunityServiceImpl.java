package com.foodapp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodapp.dto.*;
import com.foodapp.mapper.*;
import com.foodapp.model.*;
import com.foodapp.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 社区服务实现类
 */
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    
    private final CommunityPostMapper postMapper;
    private final CommunityCommentMapper commentMapper;
    private final CommunityTagMapper tagMapper;
    private final CommunityLikeMapper likeMapper;
    private final CommunityPostImageMapper postImageMapper;
    private final UserMapper userMapper;
    private final CommunityPostTagMapper postTagMapper;
    
    @Override
    @Transactional
    public Long createPost(Long userId, PostRequest request) {
        try {
            // 创建帖子
            CommunityPost post = new CommunityPost();
            post.setTitle(request.getTitle());
            post.setContent(request.getContent());
            post.setUserId(userId);
            post.setViewCount(0);
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setStatus(1);
            
            // 保存帖子
            postMapper.insert(post);
            Long postId = post.getId();
            
            // 保存帖子图片
            if (request.getImages() != null && !request.getImages().isEmpty()) {
                // 逐个保存图片，避免批量保存可能存在的问题
                for (int i = 0; i < request.getImages().size(); i++) {
                    CommunityPostImage image = new CommunityPostImage();
                    image.setPostId(postId);
                    image.setImageUrl(request.getImages().get(i));
                    image.setSortOrder(i);
                    postImageMapper.insert(image);
                }
            }
            
            // 保存帖子标签
            if (request.getTags() != null && !request.getTags().isEmpty()) {
                for (String tag : request.getTags()) {
                    // 查找或创建标签
                    CommunityTag communityTag = tagMapper.selectOne(
                        new LambdaQueryWrapper<CommunityTag>()
                            .eq(CommunityTag::getName, tag)
                    );
                    
                    if (communityTag == null) {
                        communityTag = new CommunityTag();
                        communityTag.setName(tag);
                        communityTag.setUseCount(1);
                        communityTag.setStatus(1);
                        tagMapper.insert(communityTag);
                    } else {
                        communityTag.setUseCount(communityTag.getUseCount() + 1);
                        tagMapper.updateById(communityTag);
                    }
                }
            }
            
            return postId;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("创建帖子失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional
    public boolean updatePost(Long userId, Long postId, PostRequest request) {
        // 查询帖子
        CommunityPost post = postMapper.selectById(postId);
        if (post == null || !post.getUserId().equals(userId)) {
            return false;
        }
        
        // 更新帖子
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        postMapper.updateById(post);
        
        // 更新图片 (先删除再添加)
        postImageMapper.delete(
            new LambdaQueryWrapper<CommunityPostImage>()
                .eq(CommunityPostImage::getPostId, postId)
        );
        
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            postImageMapper.insertBatch(postId, request.getImages());
        }
        
        // 更新标签 (这里应该处理标签的更新，但示例代码简化处理)
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean deletePost(Long userId, Long postId) {
        CommunityPost post = postMapper.selectById(postId);
        if (post == null || !post.getUserId().equals(userId)) {
            return false;
        }
        
        // 删除帖子 (设置状态为0，逻辑删除)
        post.setStatus(0);
        postMapper.updateById(post);
        
        return true;
    }
    
    @Override
    public PageResult<PostListResponse> getPostList(Long userId, int page, int pageSize, String filter) {
        // 构建分页对象
        Page<CommunityPost> pageParam = new Page<>(page, pageSize);
        
        // 查询帖子列表
        IPage<CommunityPost> postPage = postMapper.selectPostList(pageParam, filter, userId);
        
        // 组装返回结果
        List<PostListResponse> result = new ArrayList<>();
        
        for (CommunityPost post : postPage.getRecords()) {
            PostListResponse response = new PostListResponse();
            BeanUtils.copyProperties(post, response);
            
            // 设置作者信息
            if (post.getAuthor() != null) {
                UserInfoDTO author = new UserInfoDTO();
                BeanUtils.copyProperties(post.getAuthor(), author);
                response.setAuthor(author);
            }
            
            // 设置图片
            response.setImages(post.getImages());
            
            // 设置标签
            response.setTags(post.getTags());
            
            result.add(response);
        }
        
        return new PageResult<PostListResponse>(result, postPage.getTotal(), page, pageSize);
    }
    
    @Override
    @Transactional
    public PostDetailResponse getPostDetail(Long userId, Long postId) {
        // 增加浏览量
        postMapper.increaseViewCount(postId);
        
        // 查询帖子详情
        CommunityPost post = postMapper.selectPostDetail(postId, userId);
        if (post == null) {
            return null;
        }
        
        // 组装返回结果
        PostDetailResponse response = new PostDetailResponse();
        BeanUtils.copyProperties(post, response);
        
        // 设置作者信息
        if (post.getAuthor() != null) {
            UserInfoDTO author = new UserInfoDTO();
            BeanUtils.copyProperties(post.getAuthor(), author);
            response.setAuthor(author);
        }
        
        // 设置图片
        response.setImages(post.getImages());
        
        // 设置标签
        response.setTags(post.getTags());
        
        // 查询评论
        List<CommunityComment> comments = commentMapper.selectCommentsByPostId(postId, userId);
        
        // 处理评论，组装成树形结构
        // 1. 按根评论和子评论分组
        Map<Long, List<CommunityComment>> rootCommentMap = comments.stream()
            .filter(c -> c.getRootId() == null)
            .collect(Collectors.toMap(CommunityComment::getId, c -> new ArrayList<>(), (o, n) -> o));
        
        List<CommunityComment> childComments = comments.stream()
            .filter(c -> c.getRootId() != null)
            .collect(Collectors.toList());
        
        // 2. 将子评论放入对应的根评论
        for (CommunityComment childComment : childComments) {
            if (rootCommentMap.containsKey(childComment.getRootId())) {
                rootCommentMap.get(childComment.getRootId()).add(childComment);
            }
        }
        
        // 3. 构建评论树
        List<CommentResponse> commentResponses = new ArrayList<>();
        for (Map.Entry<Long, List<CommunityComment>> entry : rootCommentMap.entrySet()) {
            CommunityComment rootComment = comments.stream()
                .filter(c -> c.getId().equals(entry.getKey()))
                .findFirst().orElse(null);
            
            if (rootComment != null) {
                CommentResponse rootResponse = convertToCommentResponse(rootComment);
                
                // 添加子评论
                List<CommentResponse> childResponses = entry.getValue().stream()
                    .map(this::convertToCommentResponse)
                    .collect(Collectors.toList());
                
                rootResponse.setChildren(childResponses);
                commentResponses.add(rootResponse);
            }
        }
        
        response.setComments(commentResponses);
        
        return response;
    }
    
    @Override
    @Transactional
    public Long createComment(Long userId, Long postId, CommentRequest request) {
        // 查询帖子是否存在
        CommunityPost post = postMapper.selectById(postId);
        if (post == null) {
            return null;
        }
        
        // 创建评论
        CommunityComment comment = new CommunityComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        comment.setRootId(request.getRootId());
        comment.setLikeCount(0);
        comment.setStatus(1);
        
        commentMapper.insert(comment);
        
        // 更新帖子评论数
        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);
        
        return comment.getId();
    }
    
    @Override
    @Transactional
    public boolean deleteComment(Long userId, Long commentId) {
        CommunityComment comment = commentMapper.selectById(commentId);
        if (comment == null || !comment.getUserId().equals(userId)) {
            return false;
        }
        
        // 设置评论状态为删除
        comment.setStatus(0);
        commentMapper.updateById(comment);
        
        // 更新帖子评论数
        CommunityPost post = postMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postMapper.updateById(post);
        }
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean likePost(Long userId, Long postId, boolean liked) {
        // 查询帖子
        CommunityPost post = postMapper.selectById(postId);
        if (post == null) {
            return false;
        }
        
        // 查询用户是否已点赞
        CommunityLike like = likeMapper.selectByUserAndTarget(userId, postId, 1);
        
        // 处理点赞逻辑
        if (like == null && liked) {
            // 未点赞，现在要点赞
            like = new CommunityLike();
            like.setUserId(userId);
            like.setTargetId(postId);
            like.setTargetType(1); // 1表示帖子
            like.setStatus(1);
            likeMapper.insert(like);
            
            // 更新帖子点赞数
            post.setLikeCount(post.getLikeCount() + 1);
            postMapper.updateById(post);
            
        } else if (like != null && !liked) {
            // 已点赞，现在要取消点赞
            likeMapper.deleteById(like.getId());
            
            // 更新帖子点赞数
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postMapper.updateById(post);
        }
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean likeComment(Long userId, Long commentId, boolean liked) {
        // 查询评论
        CommunityComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return false;
        }
        
        // 查询用户是否已点赞
        CommunityLike like = likeMapper.selectByUserAndTarget(userId, commentId, 2);
        
        // 处理点赞逻辑
        if (like == null && liked) {
            // 未点赞，现在要点赞
            like = new CommunityLike();
            like.setUserId(userId);
            like.setTargetId(commentId);
            like.setTargetType(2); // 2表示评论
            like.setStatus(1);
            likeMapper.insert(like);
            
            // 更新评论点赞数
            commentMapper.updateLikeCount(commentId, 1);
            
        } else if (like != null && !liked) {
            // 已点赞，现在要取消点赞
            likeMapper.deleteById(like.getId());
            
            // 更新评论点赞数
            commentMapper.updateLikeCount(commentId, -1);
        }
        
        return true;
    }
    
    @Override
    public List<String> getHotTags(int limit) {
        List<CommunityTag> tags = tagMapper.selectHotTags(limit);
        return tags.stream().map(CommunityTag::getName).collect(Collectors.toList());
    }
    
    /**
     * 将评论实体转换为评论响应DTO
     */
    private CommentResponse convertToCommentResponse(CommunityComment comment) {
        CommentResponse response = new CommentResponse();
        BeanUtils.copyProperties(comment, response);
        
        // 设置作者信息
        if (comment.getAuthor() != null) {
            UserInfoDTO author = new UserInfoDTO();
            BeanUtils.copyProperties(comment.getAuthor(), author);
            response.setAuthor(author);
        }
        
        return response;
    }
    
    @Override
    public PageResult<PostListResponse> getAdminPostList(int page, int pageSize, String keyword, String tag, String status) {
        try {
            // 构建查询条件
            LambdaQueryWrapper<CommunityPost> queryWrapper = new LambdaQueryWrapper<>();
            
            // 关键词搜索（标题和内容）
            if (StringUtils.hasText(keyword)) {
                queryWrapper.like(CommunityPost::getTitle, keyword)
                    .or()
                    .like(CommunityPost::getContent, keyword);
            }
            
            // 根据状态筛选
            if (!"all".equals(status)) {
                queryWrapper.eq(CommunityPost::getStatus, "normal".equals(status) ? 1 : 0);
            }
            
            // 排序：先按状态，再按创建时间倒序
            queryWrapper.orderByDesc(CommunityPost::getStatus)
                .orderByDesc(CommunityPost::getCreateTime);
            
            // 分页查询
            Page<CommunityPost> pageParam = new Page<>(page, pageSize);
            IPage<CommunityPost> pageResult = postMapper.selectPage(pageParam, queryWrapper);
            
            List<CommunityPost> records = pageResult.getRecords();
            List<PostListResponse> resultList = new ArrayList<>();
            
            if (records != null && !records.isEmpty()) {
                // 获取所有用户ID
                List<Long> userIds = records.stream()
                    .map(CommunityPost::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
                
                // 批量查询用户信息
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
                
                // 获取所有帖子ID
                List<Long> postIds = records.stream()
                    .map(CommunityPost::getId)
                    .collect(Collectors.toList());
                
                // 查询帖子图片
                Map<Long, List<String>> postImagesMap = new HashMap<>();
                List<CommunityPostImage> postImages = postImageMapper.selectList(
                    new LambdaQueryWrapper<CommunityPostImage>()
                        .in(CommunityPostImage::getPostId, postIds)
                        .orderByAsc(CommunityPostImage::getSortOrder)
                );
                
                for (CommunityPostImage image : postImages) {
                    postImagesMap.computeIfAbsent(image.getPostId(), k -> new ArrayList<>())
                        .add(image.getImageUrl());
                }
                
                // 查询帖子标签
                Map<Long, List<String>> postTagsMap = new HashMap<>();
                if (postIds.size() > 0) {
                    // 查询帖子-标签关联
                    List<Map<String, Object>> postTagRelations = postTagMapper.selectPostTags(postIds);
                    
                    for (Map<String, Object> relation : postTagRelations) {
                        Long postId = (Long) relation.get("postId");
                        String tagName = (String) relation.get("tagName");
                        
                        postTagsMap.computeIfAbsent(postId, k -> new ArrayList<>())
                            .add(tagName);
                    }
                }
                
                // 转换为响应对象
                for (CommunityPost post : records) {
                    PostListResponse response = new PostListResponse();
                    BeanUtils.copyProperties(post, response);
                    
                    // 设置作者信息
                    User user = userMap.get(post.getUserId());
                    if (user != null) {
                        UserInfoDTO authorDto = new UserInfoDTO();
                        authorDto.setId(user.getId());
                        authorDto.setUsername(user.getUsername());
                        authorDto.setAvatar(user.getAvatar());
                        response.setAuthor(authorDto);
                    }
                    
                    // 设置图片
                    response.setImages(postImagesMap.getOrDefault(post.getId(), new ArrayList<>()));
                    
                    // 设置标签
                    response.setTags(postTagsMap.getOrDefault(post.getId(), new ArrayList<>()));
                    
                    // 管理员视角，默认未点赞
                    response.setLiked(false);
                    
                    resultList.add(response);
                }
            }
            
            return new PageResult<PostListResponse>(resultList, pageResult.getTotal(), (int)pageResult.getCurrent(), (int)pageResult.getSize());
        } catch (Exception e) {
            e.printStackTrace();
            return new PageResult<PostListResponse>(new ArrayList<>(), 0, page, pageSize);
        }
    }
    
    @Override
    @Transactional
    public boolean updatePostStatus(Long postId, Integer status) {
        try {
            CommunityPost post = postMapper.selectById(postId);
            if (post == null) {
                return false;
            }
            
            post.setStatus(status);
            post.setUpdateTime(LocalDateTime.now());
            
            return postMapper.updateById(post) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean deletePostPermanently(Long postId) {
        try {
            // 查询帖子是否存在
            CommunityPost post = postMapper.selectById(postId);
            if (post == null) {
                return false;
            }
            
            // 删除帖子相关数据
            // 1. 删除点赞记录
            likeMapper.delete(new LambdaQueryWrapper<CommunityLike>()
                .eq(CommunityLike::getTargetId, postId)
                .eq(CommunityLike::getTargetType, 1));
                
            // 2. 删除评论点赞记录
            List<CommunityComment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<CommunityComment>()
                    .eq(CommunityComment::getPostId, postId)
            );
            
            if (!comments.isEmpty()) {
                List<Long> commentIds = comments.stream()
                    .map(CommunityComment::getId)
                    .collect(Collectors.toList());
                
                likeMapper.delete(new LambdaQueryWrapper<CommunityLike>()
                    .in(CommunityLike::getTargetId, commentIds)
                    .eq(CommunityLike::getTargetType, 2));
                
                // 3. 删除评论
                commentMapper.delete(new LambdaQueryWrapper<CommunityComment>()
                    .eq(CommunityComment::getPostId, postId));
            }
            
            // 4. 删除帖子图片
            postImageMapper.delete(new LambdaQueryWrapper<CommunityPostImage>()
                .eq(CommunityPostImage::getPostId, postId));
                
            // 5. 删除帖子标签关联
            postTagMapper.delete(new LambdaQueryWrapper<CommunityPostTag>()
                .eq(CommunityPostTag::getPostId, postId));
                
            // 6. 删除帖子
            return postMapper.deleteById(postId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("删除帖子失败: " + e.getMessage());
        }
    }
    
    @Override
    public PageResult<CommentResponse> getAdminCommentList(int page, int pageSize, String keyword, Long postId, String status) {
        try {
            // 构建查询条件
            LambdaQueryWrapper<CommunityComment> queryWrapper = new LambdaQueryWrapper<>();
            
            // 关键词搜索（内容）
            if (StringUtils.hasText(keyword)) {
                queryWrapper.like(CommunityComment::getContent, keyword);
            }
            
            // 根据帖子ID筛选
            if (postId != null) {
                queryWrapper.eq(CommunityComment::getPostId, postId);
            }
            
            // 根据状态筛选
            if (!"all".equals(status)) {
                queryWrapper.eq(CommunityComment::getStatus, "normal".equals(status) ? 1 : 0);
            }
            
            // 排序：先按状态，再按创建时间倒序
            queryWrapper.orderByDesc(CommunityComment::getStatus)
                .orderByDesc(CommunityComment::getCreateTime);
            
            // 分页查询
            Page<CommunityComment> pageParam = new Page<>(page, pageSize);
            IPage<CommunityComment> pageResult = commentMapper.selectPage(pageParam, queryWrapper);
            
            List<CommunityComment> records = pageResult.getRecords();
            List<CommentResponse> resultList = new ArrayList<>();
            
            if (records != null && !records.isEmpty()) {
                // 获取所有用户ID
                List<Long> userIds = records.stream()
                    .map(CommunityComment::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
                
                // 批量查询用户信息
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
                
                // 转换为响应对象
                for (CommunityComment comment : records) {
                    CommentResponse response = new CommentResponse();
                    BeanUtils.copyProperties(comment, response);
                    
                    // 设置作者信息
                    User user = userMap.get(comment.getUserId());
                    if (user != null) {
                        UserInfoDTO authorDto = new UserInfoDTO();
                        authorDto.setId(user.getId());
                        authorDto.setUsername(user.getUsername());
                        authorDto.setAvatar(user.getAvatar());
                        response.setAuthor(authorDto);
                    }
                    
                    // 管理员视角，默认未点赞
                    response.setLiked(false);
                    
                    resultList.add(response);
                }
            }
            
            return new PageResult<CommentResponse>(resultList, pageResult.getTotal(), (int)pageResult.getCurrent(), (int)pageResult.getSize());
        } catch (Exception e) {
            e.printStackTrace();
            return new PageResult<CommentResponse>(new ArrayList<>(), 0, page, pageSize);
        }
    }
    
    @Override
    public List<CommentResponse> getPostComments(Long postId) {
        try {
            // 查询指定帖子的所有评论
            LambdaQueryWrapper<CommunityComment> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CommunityComment::getPostId, postId)
                .orderByDesc(CommunityComment::getCreateTime);
            
            List<CommunityComment> comments = commentMapper.selectList(queryWrapper);
            List<CommentResponse> resultList = new ArrayList<>();
            
            if (comments != null && !comments.isEmpty()) {
                // 获取所有用户ID
                List<Long> userIds = comments.stream()
                    .map(CommunityComment::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
                
                // 批量查询用户信息
                List<User> users = userMapper.selectBatchIds(userIds);
                Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
                
                // 转换为响应对象
                for (CommunityComment comment : comments) {
                    CommentResponse response = new CommentResponse();
                    BeanUtils.copyProperties(comment, response);
                    
                    // 设置作者信息
                    User user = userMap.get(comment.getUserId());
                    if (user != null) {
                        UserInfoDTO authorDto = new UserInfoDTO();
                        authorDto.setId(user.getId());
                        authorDto.setUsername(user.getUsername());
                        authorDto.setAvatar(user.getAvatar());
                        response.setAuthor(authorDto);
                    }
                    
                    response.setLiked(false);
                    resultList.add(response);
                }
            }
            
            return resultList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    @Override
    @Transactional
    public boolean updateCommentStatus(Long commentId, Integer status) {
        try {
            CommunityComment comment = commentMapper.selectById(commentId);
            if (comment == null) {
                return false;
            }
            
            comment.setStatus(status);
            comment.setUpdateTime(LocalDateTime.now());
            
            return commentMapper.updateById(comment) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean deleteCommentPermanently(Long commentId) {
        try {
            // 查询评论是否存在
            CommunityComment comment = commentMapper.selectById(commentId);
            if (comment == null) {
                return false;
            }
            
            // 删除评论相关数据
            // 1. 删除点赞记录
            likeMapper.delete(new LambdaQueryWrapper<CommunityLike>()
                .eq(CommunityLike::getTargetId, commentId)
                .eq(CommunityLike::getTargetType, 2));
                
            // 2. 递归删除子评论
            List<CommunityComment> childComments = commentMapper.selectList(
                new LambdaQueryWrapper<CommunityComment>()
                    .eq(CommunityComment::getParentId, commentId)
            );
            
            if (!childComments.isEmpty()) {
                for (CommunityComment childComment : childComments) {
                    deleteCommentPermanently(childComment.getId());
                }
            }
            
            // 3. 更新帖子评论计数
            CommunityPost post = postMapper.selectById(comment.getPostId());
            if (post != null && post.getCommentCount() > 0) {
                post.setCommentCount(post.getCommentCount() - 1);
                postMapper.updateById(post);
            }
            
            // 4. 删除评论
            return commentMapper.deleteById(commentId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("删除评论失败: " + e.getMessage());
        }
    }
    
    @Override
    public PageResult<CommunityTag> getTagList(int page, int pageSize, String keyword, String status) {
        try {
            // 构建查询条件
            LambdaQueryWrapper<CommunityTag> queryWrapper = new LambdaQueryWrapper<>();
            
            // 关键词搜索（标签名）
            if (StringUtils.hasText(keyword)) {
                queryWrapper.like(CommunityTag::getName, keyword);
            }
            
            // 根据状态筛选
            if (!"all".equals(status)) {
                queryWrapper.eq(CommunityTag::getStatus, "normal".equals(status) ? 1 : 0);
            }
            
            // 排序：先按使用次数降序，再按创建时间
            queryWrapper.orderByDesc(CommunityTag::getUseCount)
                .orderByDesc(CommunityTag::getCreateTime);
            
            // 分页查询
            Page<CommunityTag> pageParam = new Page<>(page, pageSize);
            IPage<CommunityTag> pageResult = tagMapper.selectPage(pageParam, queryWrapper);
            
            return new PageResult<CommunityTag>(
                pageResult.getRecords(),
                pageResult.getTotal(),
                (int)pageResult.getCurrent(),
                (int)pageResult.getSize()
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new PageResult<CommunityTag>(new ArrayList<>(), 0, page, pageSize);
        }
    }
    
    @Override
    @Transactional
    public Long createTag(String name) {
        try {
            // 检查标签是否已存在
            CommunityTag existingTag = tagMapper.selectOne(
                new LambdaQueryWrapper<CommunityTag>()
                    .eq(CommunityTag::getName, name)
            );
            
            if (existingTag != null) {
                return null; // 标签已存在
            }
            
            // 创建新标签
            CommunityTag tag = new CommunityTag();
            tag.setName(name);
            tag.setUseCount(0);
            tag.setStatus(1);
            
            tagMapper.insert(tag);
            return tag.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    @Transactional
    public boolean updateTagStatus(Long tagId, Integer status) {
        try {
            CommunityTag tag = tagMapper.selectById(tagId);
            if (tag == null) {
                return false;
            }
            
            tag.setStatus(status);
            tag.setUpdateTime(LocalDateTime.now());
            
            return tagMapper.updateById(tag) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean deleteTag(Long tagId) {
        try {
            // 查询标签是否存在
            CommunityTag tag = tagMapper.selectById(tagId);
            if (tag == null) {
                return false;
            }
            
            // 检查标签是否正在使用
            if (tag.getUseCount() > 0) {
                return false; // 标签正在被使用，不能删除
            }
            
            // 删除标签
            return tagMapper.deleteById(tagId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public Map<String, Object> getCommunityStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 总帖子数
            Long totalPosts = postMapper.selectCount(null);
            statistics.put("totalPosts", totalPosts);
            
            // 今日新增帖子数
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            Long todayPosts = postMapper.selectCount(
                new LambdaQueryWrapper<CommunityPost>()
                    .ge(CommunityPost::getCreateTime, today)
            );
            statistics.put("todayPosts", todayPosts);
            
            // 总评论数
            Long totalComments = commentMapper.selectCount(null);
            statistics.put("totalComments", totalComments);
            
            // 今日新增评论数
            Long todayComments = commentMapper.selectCount(
                new LambdaQueryWrapper<CommunityComment>()
                    .ge(CommunityComment::getCreateTime, today)
            );
            statistics.put("todayComments", todayComments);
            
            // 标签数量
            Long totalTags = tagMapper.selectCount(null);
            statistics.put("totalTags", totalTags);
            
            // 热门标签（前5个）
            List<CommunityTag> hotTags = tagMapper.selectList(
                new LambdaQueryWrapper<CommunityTag>()
                    .orderByDesc(CommunityTag::getUseCount)
                    .last("LIMIT 5")
            );
            statistics.put("hotTags", hotTags);
            
            return statistics;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("error", "获取统计数据失败");
            return emptyResult;
        }
    }
} 