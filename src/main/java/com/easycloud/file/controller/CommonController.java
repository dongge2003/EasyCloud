package com.easycloud.file.controller;


import com.easycloud.common.result.Result;
import com.easycloud.file.model.dto.InitUploadDto;
import com.easycloud.file.model.vo.InitUploadVo;
import com.easycloud.file.service.CommonService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;



@Slf4j
@RestController
@RequestMapping("/api/common")
@RequiredArgsConstructor
@Tag(name = "通用接口")
@CrossOrigin
public class CommonController {
    private final CommonService commonService;


    /**
     * 上传文件
     *
     * @param parentId 父ID
     * @param filename 文件名
     * @param fileSize 文件大小
     * @param fileMd5  文件MD5
     * @param file     文件
     * @return {@link Result }<{@link String }>
     */
    @PostMapping("/upload")
    public Result<String> uploadFile(
            @RequestParam("parentId") Long parentId,
            @RequestParam("filename") String filename,
            @RequestParam("fileSize") Long fileSize,
            @RequestParam("fileMd5") String fileMd5,
            @RequestParam("file") MultipartFile file) {
        log.info("小文件上传 {} {} {} {} {}", parentId, filename, fileSize, fileMd5, file.getOriginalFilename());

        return commonService.uploadFile(parentId, filename, fileMd5, file);
    }


    /**
     * 初始化上传
     *
     * @param initUploadDto 请求
     * @return {@link Result }<{@link InitUploadVo }>
     */
    @PostMapping("/init")
    public Result<InitUploadVo> initUpload(@RequestBody InitUploadDto initUploadDto) {
        //创建文件记录 + 返回 chunkSize / totalChunks
        log.info("分片上传初始化 {}", initUploadDto);

        InitUploadVo res = commonService.initUpload(initUploadDto);

        return Result.success(res);

    }

    /**
     * 上传分块
     *
     * @param uploadId        分片信息ID
     * @param chunkIndex    区块索引
     * @param multipartFile 多部分文件
     * @return {@link Result }<{@link String }>
     */
    @PostMapping("/upload/chunk")
    public Result<String> uploadChunk(
            @RequestParam("uploadId") String uploadId,
            @RequestParam("chunkIndex") int chunkIndex,
            @RequestParam("file") MultipartFile multipartFile){
        //保存分片文件 + 写 chunk 表 + 更新已上传数量
        log.info("上传分片 uploadId:{}  chunkIndex:{}  filename:{}", uploadId, chunkIndex, multipartFile.getOriginalFilename());

        commonService.uploadChunk(uploadId,chunkIndex,multipartFile);

        return Result.success("分片" + chunkIndex + "上传成功");
    }


    /**
     * 检查上传
     *
     * @param uploadId 分片信息ID
     * @return {@link Result }<{@link String }>
     */
    @GetMapping("/check")
    public Result<String> checkUpload(@RequestParam("uploadId") String uploadId) {
        //check	查询已上传分片（支持断点续传）
        //complete	校验分片完整性 + 合并文件
        log.info("检查分片 {}", uploadId);

        boolean allUploaded = commonService.checkUpload(uploadId);

        return allUploaded ? Result.success("ok") : Result.error("上传失败");
    }

    /**
     * 合并文件
     *
     * @param uploadId 分片信息ID
     * @return {@link Result }<{@link String }>
     */
    @PostMapping("/complete")
    public Result<String> completeUpload(@RequestParam("uploadId") String uploadId){
        //complete	校验分片完整性 + 合并文件
        log.info("合并文件{}", uploadId);

        commonService.completeUpload(uploadId);

        return Result.success("文件合并成功");
    }


    /**
     * 下载文件
     *
     * @param fileId 文件ID
     * @return {@link ResponseEntity }<{@link InputStreamResource }>
     * @throws IOException
     */
    @GetMapping("/download/file")
    public ResponseEntity<InputStreamResource> downloadFile(@RequestParam("fileId") Long fileId) throws IOException {
        log.info("下载文件 {}", fileId);

        return commonService.downloadFile(fileId);
    }


    /**
     * 下载所有文件
     *
     * @param shareCode 共享代码
     * @return {@link ResponseEntity }<{@link InputStreamResource }>
     */
    @GetMapping("/download/file/all")
    public ResponseEntity<InputStreamResource> downloadAllFiles(@RequestParam("shareCode") String shareCode) {
        log.info("打包下载所有文件 {}", shareCode);

        return commonService.downloadAllFiles(shareCode);
    }


    /**
     * 预览
     *
     * @param fileId 文件ID
     * @return {@link Result }<{@link String }>
     */
    @GetMapping("/preview/url")
    public Result<String> preview(@RequestParam("fileId") Long fileId) {
        String url = commonService.getPreviewUrl(fileId);
        log.info("生成预览url {}", url);
        return Result.success(url);
    }




}

