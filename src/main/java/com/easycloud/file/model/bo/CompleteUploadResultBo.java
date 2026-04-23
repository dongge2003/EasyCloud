package com.easycloud.file.model.bo;

public class CompleteUploadResultBo {
    private final String objectKey;
    private final String url;

    public CompleteUploadResultBo(String objectKey, String url) {
        this.objectKey = objectKey;
        this.url = url;
    }

    public String getObjectKey() {
        return objectKey;
    }

    public String getUrl() {
        return url;
    }
}
