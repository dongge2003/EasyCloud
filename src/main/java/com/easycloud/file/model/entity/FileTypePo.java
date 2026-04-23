package com.easycloud.file.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author author
 * @since 2026-03-04
 */
@Data
@TableName("file_type")
public class FileTypePo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件后缀
     */
    private String suffix;

    /**
     * 文件类型
     */
    private String type;


}
