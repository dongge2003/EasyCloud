package com.easycloud.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easycloud.user.model.entity.UserPo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper extends BaseMapper<UserPo> {
    @Select("select * from user where username = #{name}")
    UserPo getByUserName(String name);

    @Select("select * from user where id = #{userId}")
    UserPo getById(Long userId);

    @Insert("insert into user(username,password,email,avatar,role,space_total,space_used,status,create_time,update_time,last_login_time) values(#{username},#{password},#{email},#{avatar},#{role},#{spaceTotal},#{spaceUsed},#{status},#{createTime},#{updateTime},#{lastLoginTime})")
    void addUser(UserPo userPO);

    @Update("update user set space_used = #{spaceUsed},update_time = #{updateTime} where id = #{id}")
    void updateSpaceUsedById(UserPo userPo);


    @Select("select * from user where email = #{email}")
    UserPo getByEmail(String email);

    @Update("update user set password = #{newPassword} where id = #{userId}")
    void updatePasswordById(@Param("userId") Long userId, @Param("newPassword") String newPassword);
}
