package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM users WHERE user_name = #{userName} AND is_delete = '0'")
    User findByUserName(@Param("userName") String userName);

    /**
     * 根据用户编码查询用户
     */
    @Select("SELECT * FROM users WHERE user_code = #{userCode} AND is_delete = '0'")
    User findByUserCode(@Param("userCode") String userCode);
}
