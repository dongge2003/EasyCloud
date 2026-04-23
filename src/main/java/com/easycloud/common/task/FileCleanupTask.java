package com.easycloud.common.task;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easycloud.file.mapper.FileInfoMapper;
import com.easycloud.file.model.entity.FileInfoPo;
import com.easycloud.file.service.ObjectStorageService;
import com.easycloud.file.service.StorageFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class FileCleanupTask {
    //todo 定时清除用户已经删除的文件

//    @Autowired
//    private FileInfoMapper fileInfoMapper;
//    @Autowired
//    private StorageFactory storageFactory;
//
//
//    @Scheduled(cron = "0 0 1 * * ?")
//    public void deleteExpiredFiles(){
//        // 获取所有已删除的文件
//
//        List<FileInfoPo> fileInfoPos = fileInfoMapper.selectList(new QueryWrapper<FileInfoPo>().eq("delete_flag", (byte) 1));
//        for (FileInfoPo fileInfoPo : fileInfoPos) {
//            String filePath = fileInfoPo.getFilePath();
//
//            ObjectStorageService objectStorageService = storageFactory.get();
//
//            //todo 删除文件
//        }
//    }
}
