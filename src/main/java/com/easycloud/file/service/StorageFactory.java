package com.easycloud.file.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StorageFactory {

    @Value("${storage.type}")
    private String storageType;

    //Spring 自动注入所有实现
    private final Map<String, ObjectStorageService> serviceMap;

    public StorageFactory(Map<String, ObjectStorageService> serviceMap) {
        this.serviceMap = serviceMap;
    }

    public ObjectStorageService get() {
        ObjectStorageService service = serviceMap.get(storageType);
        if (service == null) {
            throw new RuntimeException("不支持的存储类型: " + storageType);
        }
        return service;
    }
}
