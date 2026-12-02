package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.CommunityTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区标签Mapper接口
 */
@Mapper
public interface CommunityTagMapper extends BaseMapper<CommunityTag> {
    
    /**
     * 批量插入标签
     * @param tags 标签列表
     * @return 影响行数
     */
    int insertBatch(@Param("tags") List<String> tags);
    
    /**
     * 查询帖子的标签
     * @param postId 帖子ID
     * @return 标签列表
     */
    List<String> selectTagsByPostId(@Param("postId") Long postId);
    
    /**
     * 查询热门标签
     * @param limit 限制数量
     * @return 热门标签列表
     */
    List<CommunityTag> selectHotTags(@Param("limit") int limit);
} 