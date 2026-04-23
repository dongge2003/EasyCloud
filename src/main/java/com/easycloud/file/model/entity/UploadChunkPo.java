package com.easycloud.file.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2026-04-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("upload_chunk")
public class UploadChunkPo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * fileChunkInfoId
     upload_id
     */
    @TableId(value = "upload_id", type = IdType.AUTO)
    private String uploadId;

    /**
     * 分片索引 (0, 1, 2...)
     */
    private Integer partNumber;

    /**
     * 分片的ETag（类似签名）
     */
    private String etag;

    /**
     * 分片大小
     */
    private int chunkSize;

    /**
     * 0上传中, 1完成
     */
    private Integer status;

    private LocalDateTime createdAt;


}
