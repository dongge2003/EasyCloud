package com.easycloud.file.service.impl;

import com.easycloud.file.model.bo.CompleteUploadResultBo;
import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import com.easycloud.file.service.ObjectStorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service("rustfs")
@Slf4j
@ConditionalOnProperty(name = "storage.type", havingValue = "rustfs")
public class RustFsStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.rustfs.endpoint}")
    private String endpoint;

    @Value("${storage.rustfs.accessKey}")
    private String accessKey;

    @Value("${storage.rustfs.secretKey}")
    private String secretKey;

    @Value("${storage.rustfs.bucketName}")
    private String bucketName;

    private S3Client s3;

    private S3Presigner s3Presigner;

    @PostConstruct
    public void init() {
        s3 = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();

        s3Presigner = S3Presigner.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .build();

        // 判断 bucket 是否存在
        try {
            s3.headBucket(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());

        } catch (S3Exception e) {
            // 不存在就创建
            s3.createBucket(CreateBucketRequest.builder()
                    .bucket(bucketName)
                    .build());

            log.info("创建 bucket: {}", bucketName);
        } catch (Exception e) {
            log.error("rustfs 服务不可用: {}", e.getMessage(), e);
            throw new RuntimeException("RustFS 连接失败，请检查服务是否启动", e);
        }

    }

    @Override
    public String uploadOne(InputStream in, String objectMD5, String objectName, long size) {
        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        try {
            s3.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(finalObjectName)
                            .contentLength(size) // 建议加上
                            .build(),
                    RequestBody.fromInputStream(in, size)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return finalObjectName;
    }

    @Override
    public String initUpload(String objectName, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        CreateMultipartUploadResponse response = s3.createMultipartUpload(
                CreateMultipartUploadRequest.builder()
                        .bucket(bucketName)
                        .key(finalObjectName) // ✅ 改这里
                        .build()
        );

        return response.uploadId();
    }

    @Override
    public PartUploadResultBo uploadPart(String uploadId, String objectName, int partNumber, InputStream in, long size, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        UploadPartRequest request = UploadPartRequest.builder()
                .bucket(bucketName)
                .key(finalObjectName) // ✅ 必须一致
                .uploadId(uploadId)
                .partNumber(partNumber)
                .build();

        UploadPartResponse response = s3.uploadPart(request, RequestBody.fromInputStream(in, size));

        return new PartUploadResultBo(partNumber, response.eTag());
    }

    @Override
    public String completeUpload(String uploadId, String objectName, List<PartMetaBo> parts, String objectMD5) {

        String finalObjectName = buildFinalObjectName(objectName, objectMD5);

        List<CompletedPart> completedParts = parts.stream()
                .sorted(Comparator.comparingInt(PartMetaBo::getPartNumber))
                .map(p -> CompletedPart.builder()
                        .partNumber(p.getPartNumber())
                        .eTag(p.getEtag())
                        .build())
                .collect(Collectors.toList());

        s3.completeMultipartUpload(
                CompleteMultipartUploadRequest.builder()
                        .bucket(bucketName)
                        .key(finalObjectName) // ✅ 和前面一致
                        .uploadId(uploadId)
                        .multipartUpload(
                                CompletedMultipartUpload.builder()
                                        .parts(completedParts)
                                        .build()
                        )
                        .build()
        );

        String url = endpoint + "/" + bucketName + "/" + finalObjectName;

        return finalObjectName;

//        return new CompleteUploadResultBo(finalObjectName, url);
    }

    @Override
    public InputStream download(String objectName) {
        ResponseInputStream<GetObjectResponse> object = s3.getObject(GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectName)
                .build()
        );

        return object;
    }

    @Override
    public String getPreviewUrl(String objectName) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectName)
                .build();


        PresignedGetObjectRequest presignedRequest =
                s3Presigner.presignGetObject(builder -> builder
                        .signatureDuration(Duration.ofMinutes(30)) // 链接有效期
                        .getObjectRequest(getObjectRequest)
                );

        return presignedRequest.url().toString();
    }


    @Override
    public void check() {
        try {
            s3.headBucket(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());

            log.info("RustFS 连接正常, bucket存在: {}", bucketName);

        } catch (NoSuchBucketException e) {
            log.error("RustFS bucket 不存在: {}", bucketName);
            throw new RuntimeException("bucket 不存在");

        } catch (S3Exception e) {
            log.error("RustFS 服务异常: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("RustFS 不可用");

        } catch (Exception e) {
            log.error("RustFS 连接失败", e);
            throw new RuntimeException("RustFS 不可用");
        }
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
}
