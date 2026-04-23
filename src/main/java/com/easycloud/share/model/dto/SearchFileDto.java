package com.easycloud.share.model.dto;

import lombok.Data;

@Data
public class SearchFileDto {
    private String keyword;
    private Long parentId;
}
