package com.easycloud.file.model.entity;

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
 * 文件分片记录表
 * </p>
 *
 * @author author
 * @since 2026-03-04
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("file_chunk")
public class FileChunkPo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long fileChunkInfoId;


    /**
     * 分片索引 (0, 1, 2...)
     */
    private Integer chunkIndex;

    /**
     * 分片大小
     */
    private Long chunkSize;

    /**
     * 分片临时存储路径
     */
    private String chunkPath;

    /**
     * 0上传中, 1完成
     */
    private Integer status;

    private LocalDateTime createdAt;


}
