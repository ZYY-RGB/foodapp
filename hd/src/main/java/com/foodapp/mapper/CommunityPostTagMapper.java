package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.CommunityPostTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 社区帖子标签关联Mapper接口
 */
@Mapper
public interface CommunityPostTagMapper extends BaseMapper<CommunityPostTag> {
    
    /**
     * 根据帖子ID列表查询帖子标签
     * 
     * @param postIds 帖子ID列表
     * @return 帖子标签关联关系列表
     */
    @Select("<script>" +
            "SELECT pt.post_id as postId, t.name as tagName " +
            "FROM community_post_tag pt " +
            "JOIN community_tag t ON pt.tag_id = t.id " +
            "WHERE pt.post_id IN " +
            "<foreach collection='postIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Map<String, Object>> selectPostTags(@Param("postIds") List<Long> postIds);
} 