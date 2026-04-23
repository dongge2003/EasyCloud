package com.easycloud.file.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class InitUploadVo {
    private Integer chunkSize;
    private Integer totalChunks;



    private String uploadId;



    /**
     * 是否秒传成功
     */
    private Boolean instant;





//    /**
//     * 是否断点续传
//     */
//    private Boolean resumeUpload;
//    /**
//     * 待上传处理chunk
//     */
//    private List<Long> pendingChunks;

}
