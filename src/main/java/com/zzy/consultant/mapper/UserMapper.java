package com.zzy.consultant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zzy.consultant.entity.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据邮箱查找用户
     */
    @Select("SELECT * FROM user WHERE email = #{email} AND is_active = 1")
    User findByEmail(String email);
    
    /**
     * 检查邮箱是否存在
     */
    @Select("SELECT COUNT(*) FROM user WHERE email = #{email}")
    int countByEmail(String email);
    
    /**
     * 更新最后登录时间
     */
    @Update("UPDATE user SET updated_at = NOW() WHERE id = #{userId}")
    int updateLastLoginTime(Long userId);
    
    /**
     * 根据ID查找活跃用户
     */
    @Select("SELECT * FROM user WHERE id = #{id} AND is_active = 1")
    User findActiveUserById(Long id);
}