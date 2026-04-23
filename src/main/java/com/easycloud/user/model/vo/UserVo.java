package com.easycloud.user.model.vo;

import lombok.Data;

@Data
public class UserVo {

    private String username;

    private String email;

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
}
