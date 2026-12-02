package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.CommunityLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社区点赞Mapper接口
 */
@Mapper
public interface CommunityLikeMapper extends BaseMapper<CommunityLike> {
    
    /**
     * 查询用户是否点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 点赞记录
     */
    CommunityLike selectByUserAndTarget(@Param("userId") Long userId, 
                                        @Param("targetId") Long targetId, 
                                        @Param("targetType") Integer targetType);
} 