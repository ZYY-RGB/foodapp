package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.CommunityComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区评论Mapper接口
 */
@Mapper
public interface CommunityCommentMapper extends BaseMapper<CommunityComment> {
    
    /**
     * 查询帖子下的评论列表
     * @param postId 帖子ID
     * @param userId 当前用户ID，用于判断是否点赞
     * @return 评论列表
     */
    List<CommunityComment> selectCommentsByPostId(@Param("postId") Long postId, @Param("userId") Long userId);
    
    /**
     * 增加评论的点赞数
     * @param commentId 评论ID
     * @param increment 增量，正数增加，负数减少
     * @return 影响行数
     */
    int updateLikeCount(@Param("commentId") Long commentId, @Param("increment") int increment);
} 