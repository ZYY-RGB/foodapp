package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.CommunityPostImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区帖子图片Mapper接口
 */
@Mapper
public interface CommunityPostImageMapper extends BaseMapper<CommunityPostImage> {
    
    /**
     * 批量插入帖子图片
     * @param postId 帖子ID
     * @param imageUrls 图片URL列表
     * @return 影响行数
     */
    int insertBatch(@Param("postId") Long postId, @Param("imageUrls") List<String> imageUrls);
    
    /**
     * 查询帖子图片
     * @param postId 帖子ID
     * @return 图片URL列表
     */
    List<String> selectImagesByPostId(@Param("postId") Long postId);
} 