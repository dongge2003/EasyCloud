package com.easycloud.common.task;

import com.easycloud.file.model.entity.FileTypePo;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FileTypeCache {

    // key: 后缀 suffix, value: 类型 type
    private final Map<String, String> cache = new HashMap<>();

    // 初始化 Map
    public void init(List<FileTypePo> list) {
        cache.clear();
        for (FileTypePo po : list) {
            cache.put(po.getSuffix(), po.getType());
        }
    }

    // 获取类型
    public String getType(String suffix) {
        return cache.get(suffix);
    }

    // 获取整个 Map
    public Map<String, String> getAll() {
        return cache;
    }
}
