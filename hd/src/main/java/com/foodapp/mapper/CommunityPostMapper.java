package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodapp.model.CommunityPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社区帖子Mapper接口
 */
@Mapper
public interface CommunityPostMapper extends BaseMapper<CommunityPost> {
    
    /**
     * 分页查询帖子列表
     * @param page 分页参数
     * @param filter 过滤条件
     * @param userId 当前用户ID，用于判断是否点赞
     * @return 分页结果
     */
    IPage<CommunityPost> selectPostList(Page<CommunityPost> page, @Param("filter") String filter, @Param("userId") Long userId);
    
    /**
     * 查询帖子详情
     * @param postId 帖子ID
     * @param userId 当前用户ID，用于判断是否点赞
     * @return 帖子详情
     */
    CommunityPost selectPostDetail(@Param("postId") Long postId, @Param("userId") Long userId);
    
    /**
     * 增加帖子浏览量
     * @param postId 帖子ID
     * @return 影响行数
     */
    int increaseViewCount(@Param("postId") Long postId);
} 