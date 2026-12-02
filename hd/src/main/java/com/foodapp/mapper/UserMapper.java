package com.foodapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.foodapp.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    User findByUsername(String username);
    
    User findById(Long id);
    
    int insert(User user);
    
    int update(User user);
    
    int updatePassword(@Param("id") Long id, @Param("newPassword") String newPassword);
    
    int checkUsernameExists(String username);
    
    int checkEmailExists(String email);
    
    int checkPhoneExists(String phone);
    
    /**
     * 获取所有用户
     * @return 用户列表
     */
    List<User> getAllUsers();
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响的行数
     */
    int delete(Long id);
    
    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 影响的行数
     */
    int batchDelete(@Param("ids") List<Long> ids);
    
    /**
     * 批量查询用户
     * @param idList 用户ID列表
     * @return 用户列表
     */
    @Select("<script>SELECT * FROM user WHERE id IN " +
            "<foreach collection='idList' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach></script>")
    List<User> selectBatchIds(@Param("idList") List<Long> idList);
} 