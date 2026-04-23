package com.easycloud.file.controller;

import com.easycloud.common.result.Result;
import com.easycloud.file.model.dto.CreateFolderDto;
import com.easycloud.file.model.dto.RenameFileDto;
import com.easycloud.file.model.dto.UnzipDto;
import com.easycloud.file.model.vo.BreadcrumbVo;
import com.easycloud.file.model.vo.FIleListDeleteVo;
import com.easycloud.file.model.vo.FileListVo;
import com.easycloud.file.service.FileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/file")
@Tag(name = "文件相关接口")
public class FileController {
    @Autowired
    private FileService fileService;

    @GetMapping("/list/all")
    public Result<List<FileListVo>> getFileList(Long parentId) {
        List<FileListVo> fileList = fileService.getFileList(parentId);

        return Result.success(fileList);
    }

    @GetMapping("/list/type")
    public Result<List<FileListVo>> getFileListByType(String type) {
        List<FileListVo> fileList = fileService.getFileListByType(type);

        return Result.success(fileList);
    }

    @GetMapping("/list/delete")
    public Result<List<FIleListDeleteVo>> getAllDeletedFiles() {
        List<FIleListDeleteVo> fileList = fileService.getAllDeletedFiles();

        return Result.success(fileList);
    }

    @GetMapping("/breadcrumb")
    public Result<List<BreadcrumbVo>> getBreadcrumb(Long parentId) {
        List<BreadcrumbVo> list = fileService.getBreadcrumb(parentId);
        return Result.success(list);
    }



    @PostMapping("/createFolder")
    public Result<String> createFolder(@RequestBody CreateFolderDto createFolderDto) {
        log.info("创建文件夹 {}", createFolderDto);
        fileService.createFolder(createFolderDto);

        return Result.success("创建成功");
    }

    @DeleteMapping("/delete")
    public Result<String> deleteFile(@RequestParam Long id) {
        log.info("删除文件 {}", id);
        fileService.deleteFile(id);


        return Result.success("删除成功");
    }


    @PutMapping("/rename")
    public Result<String> renameFile(@RequestBody RenameFileDto renameFileDto) {
        log.info("重命名文件 {}", renameFileDto);

        fileService.renameFile(renameFileDto);

        return Result.success("重命名成功");
    }

    @PostMapping("/search")
    public Result<List<FileListVo>> searchFile(@RequestParam String keywords) {
        log.info("搜索文件 {}", keywords);

        List<FileListVo> list = fileService.searchFile(keywords);

        return Result.success(list);
    }

    @PutMapping("/restore")
    public Result<String> restoreFile(@RequestParam Long id) {
        log.info("恢复文件 {}", id);

        fileService.restoreFile(id);

        return Result.success("恢复成功");
    }



//    @PostMapping("/unzip")
//    public Result<String> unzipFile(@RequestBody UnzipDto unzipDto) throws Exception {
//        log.info("解压文件 {}", unzipDto);
//
//        fileService.unzipFile(unzipDto);
//
//        return Result.success("解压成功");
//    }


}
