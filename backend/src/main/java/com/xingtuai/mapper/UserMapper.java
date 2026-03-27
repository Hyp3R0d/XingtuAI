package com.xingtuai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xingtuai.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserMapper extends BaseMapper<User> {
    
    @Update("UPDATE t_user SET points = points - #{points}, version = version + 1 WHERE id = #{userId} AND points >= #{points} AND version = #{version}")
    int deductPoints(@Param("userId") Long userId, @Param("points") Integer points, @Param("version") Integer version);
    
    @Update("UPDATE t_user SET points = points + #{points}, version = version + 1 WHERE id = #{userId} AND version = #{version}")
    int refundPoints(@Param("userId") Long userId, @Param("points") Integer points, @Param("version") Integer version);
    
    @Select("SELECT version FROM t_user WHERE id = #{userId}")
    Integer getVersionById(@Param("userId") Long userId);
}