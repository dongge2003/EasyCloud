package com.easycloud.file.model.dto;

import lombok.Data;

@Data
public class CreateFolderDto {
    private String folderName;
    private Long parentId;
}
