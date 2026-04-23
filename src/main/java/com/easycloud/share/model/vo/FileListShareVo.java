package com.easycloud.share.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FileListShareVo {
    private Long id;
    private String fileName;
    private String shareUrl;
    private Long fileSize;
    private Byte shareType; // 1: 密码分享 2: 无密码分享
    private String sharePassword;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
}
