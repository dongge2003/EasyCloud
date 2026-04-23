package com.easycloud.file.service.impl;


import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import com.easycloud.file.service.ObjectStorageService;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("minio")
@Slf4j
@ConditionalOnProperty(name = "storage.type", havingValue = "minio")
public class MinioStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.minio.endpoint}")
    private String endpoint;

    @Value("${storage.minio.accessKey}")
    private String accessKey;

    @Value("${storage.minio.secretKey}")
    private String secretKey;

    @Value("${storage.minio.bucketName}")
    private String bucketName;

    private MinioClient minioClient;



    @SneakyThrows
    @PostConstruct
    public void init() {
        minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();


        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("创建 bucket: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("minio 服务不可用: {}", e.getMessage(), e);
            throw new RuntimeException("minio 连接失败，请检查服务是否启动", e);

        }
    }

    @Override
    public String uploadOne(InputStream in, String objectMD5, String objectName, long size) {
        // ===== 文件名改成 MD5 =====
        String subDir = objectMD5.substring(0, 2);
        String ext = "";
        int dotIndex = objectName.lastIndexOf(".");
        if (dotIndex != -1) {
            ext = objectName.substring(dotIndex);
        }

        String fileName = objectMD5 + ext;
        String finalObjectName = subDir + "/" + fileName;

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(finalObjectName)
                            .stream(in, size, -1)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        return finalObjectName;
    }

    @Override
    public String initUpload(String objectName, String objectMD5) {
        return UUID.randomUUID().toString();
    }

    @Override
    public PartUploadResultBo uploadPart(String uploadId, String objectName, int partNumber, InputStream in, long size, String objectMD5) {
        String chunkKey = "tmp/" + uploadId + "/" + partNumber + ".chunk";
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(chunkKey)
                            .stream(in, size, -1)
                            .build()
            );
            return new PartUploadResultBo(partNumber, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String completeUpload(String uploadId, String objectName, List<PartMetaBo> parts, String fileMD5) {

        List<ComposeSource> sources = parts.stream()
                .sorted(Comparator.comparingInt(PartMetaBo::getPartNumber))
                .map(p -> ComposeSource.builder()
                        .bucket(bucketName)
                        .object("tmp/" + uploadId + "/" + p.getPartNumber() + ".chunk")
                        .build())
                .collect(Collectors.toList());

        try {
            String subDir = fileMD5.substring(0, 2);

            // ===== 文件名改成 MD5 =====
            String ext = "";
            int dotIndex = objectName.lastIndexOf(".");
            if (dotIndex != -1) {
                ext = objectName.substring(dotIndex);
            }

            String fileName = fileMD5 + ext;
            String finalObjectName = subDir + "/" + fileName;

            minioClient.composeObject(
                    ComposeObjectArgs.builder()
                            .bucket(bucketName)
                            .object(finalObjectName)
                            .sources(sources)
                            .build()
            );

            // ⚠️ URL 也要改！
            String url = endpoint + "/" + bucketName + "/" + finalObjectName;

            return finalObjectName;
//            return new CompleteUploadResultBo(finalObjectName, url);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public InputStream download(String objectName) {
        InputStream res = null;
        try {
            res = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()

            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return res;
    }

    @Override
    public String getPreviewUrl(String objectName) {
        try {
            return  minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(60 * 30) // 30分钟
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void check() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );

            log.info("MinIO 连接正常, bucket存在: {}", exists);

        } catch (Exception e) {
            log.error("MinIO 连接失败", e);
            throw new RuntimeException("MinIO 不可用");
        }
    }
}
