package com.easycloud.file.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.model.*;

import com.easycloud.file.model.bo.CompleteUploadResultBo;
import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import com.easycloud.file.service.ObjectStorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URL;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service("aliyunoss")
@ConditionalOnProperty(name = "storage.type", havingValue = "aliyunoss")
public class AliyunOssStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.aliyunoss.endpoint}")
    private String endpoint;

    @Value("${storage.aliyunoss.accessKeyId}")
    private String accessKeyId;

    @Value("${storage.aliyunoss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${storage.aliyunoss.region}")
    private String region;

    @Value("${storage.aliyunoss.bucketName}")
    private String bucketName;

    private OSS ossClient;

    @PostConstruct
    public void init() {
        DefaultCredentialProvider credentialsProvider = CredentialsProviderFactory.newDefaultCredentialProvider(accessKeyId, accessKeySecret);
        ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialsProvider)
                .region(region)
                .build();


        try {
            // 判断 bucket 是否存在
            boolean exists = ossClient.doesBucketExist(bucketName);
            if (!exists) {
                ossClient.createBucket(bucketName);
                log.info("创建 bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("aliyunoss 服务不可用: {}", e.getMessage(), e);
            throw new RuntimeException("aliyunoss 连接失败，请检查服务是否启动", e);
        }
    }

    @Override
    public String uploadOne(InputStream in, String objectMD5, String objectName, long size) {
        String finalObjectName = buildFinalObjectName(objectName, objectMD5);


        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, finalObjectName, in);
            ossClient.putObject(putObjectRequest);
        } catch (OSSException e) {
            throw new RuntimeException(e);
        } catch (ClientException e) {
            throw new RuntimeException(e);
        }

        return finalObjectName;
    }

    @Override
    public String initUpload(String objectName, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        InitiateMultipartUploadRequest request =
                new InitiateMultipartUploadRequest(bucketName, finalObjectName);

        InitiateMultipartUploadResult result =
                ossClient.initiateMultipartUpload(request);

        return result.getUploadId();
    }

    @Override
    public PartUploadResultBo uploadPart(String uploadId, String objectName, int partNumber, InputStream in, long size, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        UploadPartRequest request = new UploadPartRequest();
        request.setBucketName(bucketName);
        request.setKey(finalObjectName); // ✅ 必须一致
        request.setUploadId(uploadId);
        request.setInputStream(in);
        request.setPartSize(size);
        request.setPartNumber(partNumber);

        UploadPartResult result = ossClient.uploadPart(request);

        return new PartUploadResultBo(partNumber, result.getPartETag().getETag());
    }

    @Override
    public String completeUpload(String uploadId, String objectName, List<PartMetaBo> parts, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        List<PartETag> partETags = parts.stream()
                .sorted(Comparator.comparingInt(PartMetaBo::getPartNumber))
                .map(p -> new PartETag(p.getPartNumber(), p.getEtag()))
                .collect(Collectors.toList()); // ✅ 可变 List

        CompleteMultipartUploadResult result = ossClient.completeMultipartUpload(
                new CompleteMultipartUploadRequest(bucketName, finalObjectName, uploadId, partETags)
        );

        String url = endpoint + "/" + finalObjectName;

        return finalObjectName;

//        return new CompleteUploadResultBo(finalObjectName, url);
    }

    @Override
    public InputStream download(String objectName) {
        OSSObject ossObject = ossClient.getObject(bucketName, objectName);
        InputStream stream = ossObject.getObjectContent();

        return stream;
    }

    @Override
    public String getPreviewUrl(String objectName) {
        // 设置预签名URL过期时间，单位为毫秒。本示例以设置过期时间为1小时为例。
        Date expiration = new Date(new Date().getTime() + 3600 * 1000L);
        URL url = ossClient.generatePresignedUrl(bucketName, objectName, expiration);

        return url.toString();
    }

    private String buildFinalObjectName(String objectName, String md5) {
        String subDir = md5.substring(0, 2);

        String ext = "";
        int dotIndex = objectName.lastIndexOf(".");
        if (dotIndex != -1) {
            ext = objectName.substring(dotIndex);
        }

        return subDir + "/" + md5 + ext;
    }

    @Override
    public void check() {
        try {
            boolean exists = ossClient.doesBucketExist(bucketName);

            log.info("OSS 连接正常, {}", bucketName);

        } catch (Exception e) {
            log.error("OSS 连接失败", e);
            throw new RuntimeException("OSS 不可用");
        }
    }
}
