package com.easycloud.share.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ShareFilesDto {

    // 多个文件的ID列表
    private List<Long> fileIdList;

    // 分享方式：0=公开分享，1=密码分享
    private Byte shareType;

    // 分享密码（如果 shareType = 1 才会有值）
    private String sharePassword;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
}
