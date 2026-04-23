package com.easycloud.file.model.dto;

import lombok.Data;

@Data
public class InitUploadDto {
    private Long parentId;
    private String filename ;
    private Long fileSize;
    private String fileMd5 ;
}
