package com.easycloud.file.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;



@Data
@TableName("file_info")
public class FileInfoPo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属用户 ID
     */
    private Long userId;

    /**
     * 父文件夹 ID, 0 表示根目录
     */
    private Long parentId;

    /**
     * 文件名 (含后缀)
     */
    private String fileName;

    /**
     * 文件夹: 0 文件, 1 文件夹
     */
    private Long isFolder;

    /**
     * 文件后缀，用于分类
     */
    private String fileSuffix;

    /**
     * 文件大小 (字节)
     */
    private Long fileSize;

    /**
     * 类型
     */
    private String category;

    /**
     * 文件内容 MD5 (文件夹为 null)
     */
    private String fileMd5;

    /**
     * 物理存储路径/对象存储 Key (文件夹为 null)
     */
    private String filePath;

    /**
     * 逻辑删除: 0正常, 1回收站, 2彻底删除
     */
    private Byte deleteFlag;

    /**
     * 进入回收站时间
     */
    private LocalDateTime deleteTime;



    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
