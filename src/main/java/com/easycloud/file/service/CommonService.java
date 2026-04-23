package com.easycloud.file.service;

import com.easycloud.common.result.Result;
import com.easycloud.file.model.dto.InitUploadDto;
import com.easycloud.file.model.vo.InitUploadVo;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

public interface CommonService {
    InitUploadVo initUpload(InitUploadDto initUploadDto);

    void uploadChunk(String uploadId, int chunkIndex, MultipartFile multipartFile);

    void completeUpload(String uploadId);

    boolean checkUpload(String uploadId);

    ResponseEntity<InputStreamResource> downloadFile(Long fileId);

    String getPreviewUrl(Long fileId);

    Result<String> uploadFile(Long parentId, String filename, String fileMd5, MultipartFile file);

    ResponseEntity<InputStreamResource> downloadAllFiles(String shareCode);
}
