package com.easycloud.share.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ShareFileVo {
    private String shareUrl;
}
