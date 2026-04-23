package com.easycloud.file.model.bo;

public class PartUploadResultBo {
    private final int partNumber;
    private final String etag;

    public PartUploadResultBo(int partNumber, String etag) {
        this.partNumber = partNumber;
        this.etag = etag;
    }

    public int getPartNumber() {
        return partNumber;
    }

    public String getEtag() {
        return etag;
    }
}
