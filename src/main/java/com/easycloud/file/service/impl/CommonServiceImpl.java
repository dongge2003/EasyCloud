package com.easycloud.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easycloud.common.context.UserContext;
import com.easycloud.common.result.BusinessException;
import com.easycloud.common.result.Result;
import com.easycloud.common.result.ReturnCode;
import com.easycloud.common.task.FileTypeCache;
import com.easycloud.common.utils.FileUtils;
import com.easycloud.file.mapper.FileInfoMapper;
import com.easycloud.file.mapper.UploadChunkMapper;
import com.easycloud.file.mapper.UploadInfoMapper;
import com.easycloud.file.model.bo.PartMetaBo;
import com.easycloud.file.model.bo.PartUploadResultBo;
import com.easycloud.file.model.dto.InitUploadDto;
import com.easycloud.file.model.entity.FileInfoPo;
import com.easycloud.file.model.entity.UploadChunkPo;
import com.easycloud.file.model.entity.UploadInfoPo;
import com.easycloud.file.model.vo.InitUploadVo;
import com.easycloud.file.service.CommonService;
import com.easycloud.file.service.ObjectStorageService;
import com.easycloud.file.service.StorageFactory;
import com.easycloud.share.mapper.ShareItemMapper;
import com.easycloud.share.mapper.ShareMapper;
import com.easycloud.share.model.entity.ShareItemPo;
import com.easycloud.share.model.entity.SharePo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.easycloud.common.constant.RedisKeys.FILE_LIST_KEY_PREFIX;

@Slf4j
@RequiredArgsConstructor
@Service
public class CommonServiceImpl implements CommonService {
    private final FileInfoMapper fileInfoMapper;
    private final FileUtils fileUtils;
    private final FileTypeCache fileTypeCache;
    private final UploadInfoMapper uploadInfoMapper;
    private final UploadChunkMapper uploadChunkMapper;
    private final ShareMapper shareMapper;
    private final ShareItemMapper shareItemMapper;
    private final StringRedisTemplate redisTemplate;


    private final StorageFactory storageFactory;

    //一个分片大小
    private static final int CHUNK_SIZE = 5 * 1024 * 1024; // 5MB

    private ObjectStorageService getStorage() {
        return storageFactory.get();
    }


    @Override
    public Result<String> uploadFile(Long parentId, String filename, String fileMd5, MultipartFile file) {
        Long userId = UserContext.getUserId();

        // 如果 MD5 已存在,文件已经存在
        FileInfoPo exists = fileInfoMapper.selectOne(
                new QueryWrapper<FileInfoPo>()
                        .eq("file_md5", fileMd5)
        );

        //如果是这个文件是这个用户上传的,并且在当前目录下
        if(exists.getUserId().equals(userId) && exists.getParentId().equals(parentId)) {
            throw new BusinessException("当前目录已经存在相同文件");
        }


        if (exists != null) {
            //如果是这个文件是这个用户上传的,并且在当前目录下
            if(exists.getUserId().equals(userId) && exists.getParentId().equals(parentId)) {
                throw new BusinessException("当前目录已经存在相同文件");
            }

            log.info("秒传成功");

            //复制一个数据库记录到当前用户
            this.copyFileInfoData(userId, parentId, exists);
            this.deleteRedisCache(userId);
            return Result.success("小文件上传成功");
        }


        ObjectStorageService storage = this.getStorage();

        try {
            InputStream in = file.getInputStream();
            String path = storage.uploadOne(in, fileMd5, filename, file.getSize());

            FileInfoPo fileInfoPo = new FileInfoPo();
            fileInfoPo.setFileName(filename);
            fileInfoPo.setFileMd5(fileMd5);
            fileInfoPo.setParentId(parentId);
            fileInfoPo.setUserId(userId);
            fileInfoPo.setFileSize(file.getSize());
            fileInfoPo.setIsFolder(0L);
            fileInfoPo.setFilePath(path);
            fileInfoPo.setDeleteFlag((byte) 0);
            String fileSuffix = FileUtils.getFileExtension(path);
            fileInfoPo.setFileSuffix(fileSuffix);
            fileInfoPo.setCategory(fileTypeCache.getType(fileSuffix));
            fileInfoPo.setCreatedAt(LocalDateTime.now());
            fileInfoMapper.insert(fileInfoPo);

            this.deleteRedisCache(userId);

        } catch (Exception e){
            log.error("普通上传失败 {}", e.getMessage());
        }

        return Result.success("小文件上传成功");
    }

    private void copyFileInfoData(Long userId, Long parentId, FileInfoPo exists) {

        FileInfoPo fileInfoPo = new FileInfoPo();
        fileInfoPo.setFileName(exists.getFileName());
        fileInfoPo.setFileMd5(exists.getFileMd5());
        fileInfoPo.setParentId(parentId);
        fileInfoPo.setUserId(userId);
        fileInfoPo.setFileSize(exists.getFileSize());
        fileInfoPo.setIsFolder(0L);
        fileInfoPo.setFilePath(exists.getFilePath());
        fileInfoPo.setDeleteFlag((byte) 0);
        fileInfoPo.setFileSuffix(exists.getFileSuffix());
        fileInfoPo.setCategory(exists.getCategory());
        fileInfoPo.setCreatedAt(LocalDateTime.now());
        fileInfoMapper.insert(fileInfoPo);
    }


    @Override
    public InitUploadVo initUpload(InitUploadDto initUploadDto) {
        Long userId = UserContext.getUserId();

        InitUploadVo res = new InitUploadVo();

        List<FileInfoPo> list = fileInfoMapper.selectList(
                new QueryWrapper<FileInfoPo>()
                        .eq("file_md5", initUploadDto.getFileMd5())
                        .last("LIMIT 1")
        );

        FileInfoPo exists = list.isEmpty() ? null : list.get(0);

        if (exists != null) {
            //如果是这个文件是这个用户上传的,并且在当前目录下
            if(exists.getUserId().equals(userId) && exists.getParentId().equals(initUploadDto.getParentId())) {
                throw new BusinessException("当前目录已经存在相同文件");
            }

            log.info("秒传成功");
            //复制一个数据库记录到当前用户
            this.copyFileInfoData(userId, initUploadDto.getParentId(), exists);
            res.setInstant(true);
            this.deleteRedisCache(userId);

            return res;
        }



        ObjectStorageService storage = this.getStorage();

        String uploadId = storage.initUpload(initUploadDto.getFilename(), initUploadDto.getFileMd5());

        UploadInfoPo uploadInfo = new UploadInfoPo();
        uploadInfo.setUploadId(uploadId);
        uploadInfo.setUserId(userId);
        uploadInfo.setParentId(initUploadDto.getParentId());
        uploadInfo.setFileName(initUploadDto.getFilename());
        uploadInfo.setFileSize(initUploadDto.getFileSize());
        uploadInfo.setFileMd5(initUploadDto.getFileMd5());
        uploadInfo.setStatus(0);
        int totalChunks = (int) (initUploadDto.getFileSize() / CHUNK_SIZE + (initUploadDto.getFileSize() % CHUNK_SIZE == 0 ? 0 : 1));
        uploadInfo.setTotalChunks(totalChunks);
        uploadInfo.setChunkSize(CHUNK_SIZE);
        uploadInfo.setIsChunk(1);

        uploadInfoMapper.insert(uploadInfo);


        res.setUploadId(uploadId);
        res.setChunkSize(CHUNK_SIZE);
        res.setTotalChunks(totalChunks);
        return res;
    }

    @Override
    public void uploadChunk(String uploadId, int chunkIndex, MultipartFile multipartFile) {
        UploadInfoPo uploadInfoPo = uploadInfoMapper.selectById(uploadId);

        try{
            ObjectStorageService storage = this.getStorage();
            InputStream inputStream = multipartFile.getInputStream();

            PartUploadResultBo partUploadResultBo = storage.uploadPart(uploadId, uploadInfoPo.getFileName(), chunkIndex, inputStream, multipartFile.getSize(), uploadInfoPo.getFileMd5());


            UploadChunkPo uploadChunkPo = new UploadChunkPo();
            uploadChunkPo.setUploadId(uploadId);
            uploadChunkPo.setEtag(partUploadResultBo.getEtag());
            uploadChunkPo.setPartNumber(partUploadResultBo.getPartNumber());
            uploadChunkPo.setStatus(1);
            uploadChunkPo.setChunkSize((int) multipartFile.getSize());
            uploadChunkMapper.insert(uploadChunkPo);

        } catch (Exception e) {
            log.error("上传分片 {} 失败 {}",chunkIndex, e.getMessage());
            throw new BusinessException(ReturnCode.RC4000);
        }
    }


    @Override
    public boolean checkUpload(String uploadId) {
        List<UploadChunkPo> list = uploadChunkMapper.selectList(new QueryWrapper<UploadChunkPo>()
                .eq("upload_id", uploadId));



        boolean allUploaded = true;
        for (UploadChunkPo uploadChunkPo : list) {
            if (uploadChunkPo.getStatus() != 1) {
                allUploaded = false;
                break;
            }
        }

        //返回是否全部上传
        return allUploaded;
    }



    @Override
    public void completeUpload(String uploadId) {
        UploadInfoPo uploadInfoPo = uploadInfoMapper.selectById(uploadId);

        ObjectStorageService storage = this.getStorage();

        // 1️⃣ 查数据库所有分片
        List<UploadChunkPo> chunkList = uploadChunkMapper.selectList(new QueryWrapper<UploadChunkPo>()
                .eq("upload_id", uploadId));

        if (chunkList == null || chunkList.isEmpty()) {
            throw new BusinessException("没有分片数据");
        }

        // 2️⃣ 转成 PartMetaBo
        List<PartMetaBo> parts = chunkList.stream()
                .map(c -> new PartMetaBo(
                        c.getPartNumber(),   // 分片序号
                        c.getEtag()        // etag
                ))
                .collect(Collectors.toList());


        String path = storage.completeUpload(uploadId, uploadInfoPo.getFileName(), parts, uploadInfoPo.getFileMd5());

        log.info("文件合并完成 {}",path);


        Long userId = UserContext.getUserId();

        //写入文件信息表
        FileInfoPo fileInfoPo = new FileInfoPo();
        fileInfoPo.setUserId(userId);
        fileInfoPo.setParentId(uploadInfoPo.getParentId());
        fileInfoPo.setFileName(uploadInfoPo.getFileName());
        fileInfoPo.setIsFolder(0L);
        String fileSuffix = fileUtils.getFileExtension(uploadInfoPo.getFileName());
        fileInfoPo.setFileSuffix(fileSuffix);
        fileInfoPo.setFileSize(uploadInfoPo.getFileSize());
        fileInfoPo.setCategory(fileTypeCache.getType(fileSuffix));
        fileInfoPo.setFilePath(path);
        fileInfoPo.setDeleteFlag((byte) 0);
        fileInfoPo.setCreatedAt(LocalDateTime.now());
        fileInfoPo.setFileMd5(uploadInfoPo.getFileMd5());

        fileInfoMapper.insert(fileInfoPo);

        this.deleteRedisCache(UserContext.getUserId());

    }


    @Override
    public ResponseEntity<InputStreamResource> downloadFile(Long fileId) {
        FileInfoPo fileInfoPo = fileInfoMapper.selectById(fileId);
        String objectName = fileInfoPo.getFilePath();

        //获取文件流
        ObjectStorageService storage = this.getStorage();
        InputStream downloadIn = storage.download(objectName);

        //下载文件名
        String fileName = fileInfoPo.getFileName();

        try {
            // 包装成 Resource
            InputStreamResource resource = new InputStreamResource(downloadIn);

            // 处理中文文件名
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    // 告诉浏览器这是下载
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedFileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public ResponseEntity<InputStreamResource> downloadAllFiles(String shareCode) {
        SharePo sharePo = shareMapper.selectOne(new QueryWrapper<SharePo>().eq("share_token", shareCode));
        Long shareGroupId = sharePo.getShareGroupId();

        List<ShareItemPo> list = shareItemMapper.selectList(new QueryWrapper<ShareItemPo>().eq("share_group_id", shareGroupId));

        ObjectStorageService storage = this.getStorage();

        // 用来承载zip数据（内存流）
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
        try {
            for (ShareItemPo item : list) {
                Long fileId = item.getFileId();

                FileInfoPo fileInfoPo = fileInfoMapper.selectOne(
                        new QueryWrapper<FileInfoPo>().eq("id", fileId));

                String fileName = fileInfoPo.getFileName();
                InputStream in = storage.download(fileInfoPo.getFilePath());

                // 创建zip entry
                ZipEntry zipEntry = new ZipEntry(fileName);
                zipOutputStream.putNextEntry(zipEntry);

                // 写入文件内容
                byte[] buffer = new byte[1024];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    zipOutputStream.write(buffer, 0, len);
                }

                // 关闭当前entry
                zipOutputStream.closeEntry();
                in.close(); // 关闭输入流
            }
        } catch (IOException e) {
            log.error("打包下载错误 {}", e.getMessage());
        } finally {
            try {
                zipOutputStream.close();
            } catch (IOException e) {
                log.error("关闭zip输出流错误 {}", e.getMessage());
                throw new RuntimeException(e);
            }
        }

        // 转成输入流返回
        ByteArrayInputStream inputStream = new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
        InputStreamResource resource = new InputStreamResource(inputStream);


        String zipName = "share_" + shareCode + ".zip";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + zipName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(byteArrayOutputStream.size())
                .body(resource);
    }


    @Override
    public String getPreviewUrl(Long fileId) {
        FileInfoPo fileInfoPo = fileInfoMapper.selectById(fileId);

        String objectName = fileInfoPo.getFilePath();

        ObjectStorageService storage = this.getStorage();
        return storage.getPreviewUrl(objectName);
    }


    private void deleteRedisCache(Long userId){
        // 匹配该用户所有 cache:file:list:1:*
        String pattern = FILE_LIST_KEY_PREFIX + userId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        System.out.println(keys);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }



}
