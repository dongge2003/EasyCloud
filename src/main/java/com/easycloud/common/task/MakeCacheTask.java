package com.easycloud.common.task;

import com.easycloud.file.mapper.FileTypeMapper;
import com.easycloud.file.model.entity.FileTypePo;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class MakeCacheTask {

    private final FileTypeMapper fileTypeMapper;
    private final FileTypeCache fileTypeCache;

    public MakeCacheTask(FileTypeMapper fileTypeMapper, FileTypeCache fileTypeCache) {
        this.fileTypeMapper = fileTypeMapper;
        this.fileTypeCache = fileTypeCache;
    }

    @PostConstruct
    public void init() {
        // 查询数据库
        List<FileTypePo> list = fileTypeMapper.selectList(null);

        // 初始化 Map
        fileTypeCache.init(list);
        log.info("文件类型缓存已初始化 总数 {}", list.size());
    }
}
