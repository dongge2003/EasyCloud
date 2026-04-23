package com.easycloud.share.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ShareDataVo {
    private Long shareGroupId;
    private String sharer;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shareTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    private List<ShareDataFile> files;


    /**
     * 文件列表详细信息 VO (静态嵌套类)
     */
    @Data
    public static class ShareDataFile {

        private Long id;
        private String fileName;

        // 🚀 仅保留需要的字段：
        private String filePath; // 文件路径 (file_info.file_path)
        private Long fileSize; // 文件大小 (file_info.file_size)
        private String category; // 文件类别

         private Byte deleteFlag;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedTime; // 更新时间
    }

}
