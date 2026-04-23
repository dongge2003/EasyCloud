package com.easycloud.file.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 文件分片信息表,当有文件需要分片时,就会创建一条信息,
 * </p>
 *
 * @author author
 * @since 2026-03-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("file_chunk_info")
public class FileChunkInfoPo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long parentId;

    private String fileName;
    private String fileMd5;
    private Long fileSize;

    /**
     * 是否需要分片 0 不需要 1需要
     */
    private Integer isChunk;

    /**
     * 总分片数
     */
    private Integer totalChunks;

    /**
     * 每个分片大小
     */
    private Long chunkSize;

    /**
     * 分片保存的位置
     */
    private String chunkPathDir;

    /**
     * 状态 0开始 1成功 2失败
     */
    private Integer status;


}
