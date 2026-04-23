package com.easycloud.file.model.bo;

public class PartMetaBo {
    private final int partNumber;
    private final String etag;

    public PartMetaBo(int partNumber, String etag) {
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
