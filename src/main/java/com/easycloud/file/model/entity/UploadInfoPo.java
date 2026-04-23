package com.easycloud.file.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author author
 * @since 2026-04-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("upload_info")
public class UploadInfoPo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 上传id
     */
    @TableId
    private String uploadId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 父文件夹id
     */
    private Long parentId;

    /**
     * 文件名
     */
    private String fileName;

    private String fileMd5;

    private Long fileSize;

    private Integer isChunk;

    private Integer totalChunks;

    private Integer chunkSize;

    /**
     * s3协议,即:上传路径
     */
    private String objectName;

    private Integer status;


}
