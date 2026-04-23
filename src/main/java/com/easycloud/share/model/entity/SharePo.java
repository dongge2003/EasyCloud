package com.easycloud.share.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 文件分享表
 * </p>
 *
 * @author author
 * @since 2026-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("share")
public class SharePo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分享发起者
     */
    private Long userId;

    /**
     * 唯一分享标识（短链）
     */
    private String shareToken;

    /**
     * 多文件分享的分组ID（主记录的 id）
     */
    private Long shareGroupId;

    /**
     * 0公开 1密码分享
     */
    private Byte shareType;

    /**
     * 四位访问密码（密码分享时有值）
     */
    private String sharePassword;

    /**
     * 过期时间（null 表示永久有效）
     */
    private LocalDateTime expireTime;

    /**
     * 是否有效 (1:有效, 0:用户取消/过期)
     */
    private Integer isValid;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;


}
