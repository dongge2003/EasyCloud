package com.easycloud.user.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * user
 */
@Data
@TableName("user")
public class UserPo {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * BCrypt加密后的密码
     */
    private String password;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 0普通用户 1管理员
     */
    private Byte role;

    /**
     * 总空间，默认10GB
     */
    private Long spaceTotal;

    /**
     * 已使用空间
     */
    private Long spaceUsed;

    /**
     * 0正常 1禁用
     */
    private Byte status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    //    最后登录IP地址
    private String lastLoginIp;
}