package com.easycloud.file.service;

import com.easycloud.file.model.bo.CompleteUploadResultBo;
import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface ObjectStorageService {

    /**
     * 上传单个文件
     *
     * @param multipartFile 多部分文件
     * @return {@link String }
     */
    String uploadOne(InputStream in, String objectMD5, String objectName, long size);

    /**
     * 初始化分片上传
     *
     * @param objectName 物体名称
     * @param objectMD5  MD5对象
     * @return {@link String } 返回uploadId
     */
    String initUpload(String objectName, String objectMD5);


    /**
     * 上传部分
     *
     * @param uploadId   上传ID
     * @param objectName 物体名称
     * @param partNumber 部件编号
     * @param in         输入流
     * @param size       分片大小
     * @param objectMD5  MD5对象
     * @return {@link PartUploadResultBo }
     */
    PartUploadResultBo uploadPart(String uploadId, String objectName, int partNumber, InputStream in, long size, String objectMD5);


    /**
     * 合并分片
     *
     * @param uploadId   上传ID
     * @param objectName 物体名称
     * @param parts      部分
     * @param objectMD5  MD5对象
     * @return {@link String }
     */
    String completeUpload(String uploadId, String objectName, List<PartMetaBo> parts, String objectMD5);

    // ✅ 下载（新增）
    InputStream download(String objectName);


    /**
     * 获取预览网址
     *
     * @param objectName 物体名称
     * @return {@link String }
     */
    String getPreviewUrl(String objectName);


    void check();

}

