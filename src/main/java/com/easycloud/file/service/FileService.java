package com.easycloud.file.service;


import com.easycloud.common.result.Result;
import com.easycloud.file.model.dto.CreateFolderDto;
import com.easycloud.file.model.dto.RenameFileDto;
import com.easycloud.file.model.dto.UnzipDto;
import com.easycloud.file.model.vo.BreadcrumbVo;
import com.easycloud.file.model.vo.FIleListDeleteVo;
import com.easycloud.file.model.vo.FileListVo;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

public interface FileService {


    List<FileListVo> getFileList(Long parentId);

    List<BreadcrumbVo> getBreadcrumb(Long parentId);

    Long createFolder(CreateFolderDto createFolderDto);

    void renameFile(RenameFileDto renameFileDto);

    void deleteFile(Long id);

    List<FileListVo> searchFile(String keywords );

    void restoreFile(Long id);

    void unzipFile(UnzipDto unzipDto) throws Exception;

    List<FileListVo> getFileListByType(String type);

    List<FIleListDeleteVo> getAllDeletedFiles();


}
