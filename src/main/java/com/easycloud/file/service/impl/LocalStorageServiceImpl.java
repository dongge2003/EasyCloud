package com.easycloud.file.service.impl;


import com.easycloud.file.model.bo.CompleteUploadResultBo;
import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import com.easycloud.file.service.ObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service("local")
@ConditionalOnProperty(name = "storage.type", havingValue = "local")
public class LocalStorageServiceImpl implements ObjectStorageService {

    @Value("${storage.local.upload-dir}")
    private String upload_dir;
    @Value("${storage.local.chunk_temp_dir}")
    private String chunk_temp_dir;

    @Override
    public String uploadOne(InputStream in, String objectMD5, String objectName, long size) {
        String subDir = objectMD5.substring(0, 2);
        Path finalDir = Paths.get(upload_dir, subDir);

        // 文件扩展名
        String ext = "";
        int dotIndex = objectName.lastIndexOf(".");
        if (dotIndex != -1) {
            ext = objectName.substring(dotIndex);
        }
        // 最终文件名
        String fileName = objectMD5 + ext;


        //创建目录
        try {
            // 创建目录（如果不存在）
            Files.createDirectories(finalDir);

            // 最终文件路径
            Path targetFile = finalDir.resolve(fileName);

            // 将输入流写入文件（覆盖已存在文件）
            Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);

            // 将输入流写入文件（覆盖已存在文件）
            Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                // 关闭输入流
                if (in != null) {
                    in.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }


        String res = subDir + "/" + fileName;
        return res;
    }

    @Override
    public String initUpload(String objectName, String objectMD5) {
        String uploadId = UUID.randomUUID().toString();

        return uploadId;
    }

    @Override
    public PartUploadResultBo uploadPart(String uploadId, String objectName, int partNumber, InputStream in, long size, String objectMD5) {
        String chunkKey = uploadId + "/" + partNumber + ".chunk";
        Path chunkPath = Paths.get(chunk_temp_dir, chunkKey);
        try {
            Files.createDirectories(chunkPath.getParent());
            Files.copy(in, chunkPath, StandardCopyOption.REPLACE_EXISTING);
            return new PartUploadResultBo(partNumber, null);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String completeUpload(String uploadId, String objectName, List<PartMetaBo> parts, String objectMD5) {

    // ===== 1. 分桶目录（MD5前两位）=====
        String subDir = objectMD5.substring(0, 2);
        Path finalDir = Paths.get(upload_dir, subDir);

        // ===== 2. 生成最终文件名（MD5 + 后缀）=====
        String ext = "";
        int dotIndex = objectName.lastIndexOf(".");
        if (dotIndex != -1) {
            ext = objectName.substring(dotIndex);
        }
        String fileName = objectMD5 + ext;

        Path target = finalDir.resolve(fileName);

        try {
            // ✅ 创建最终目录
            Files.createDirectories(finalDir);

            try (OutputStream out = Files.newOutputStream(
                    target,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {
                Path chunkDir = Paths.get(chunk_temp_dir, uploadId);

                parts.stream()
                        .sorted(Comparator.comparingInt(PartMetaBo::getPartNumber))
                        .forEach(part -> {
                            Path chunkPath = chunkDir.resolve(part.getPartNumber() + ".chunk"); // ✅ 修正路径

                            try (InputStream chunkIn = Files.newInputStream(chunkPath)) {
                                chunkIn.transferTo(out);
                            } catch (IOException e) {
                                throw new RuntimeException("读取分片失败: " + chunkPath, e);
                            }
                        });
            }

            String path = subDir + "/" + fileName;
            return path;
//            return new CompleteUploadResultBo(target.toString(), target.toUri().toString());

        } catch (IOException e) {
            throw new RuntimeException("合并文件失败", e);
        }
    }

    @Override
    public InputStream download(String objectName) {
        try {
            File file = new File(upload_dir, objectName);
            return new FileInputStream(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getPreviewUrl(String objectName) {
        return "";
    }

    @Override
    public void check() {
        log.info("本地储存: {}", upload_dir);
    }
}
