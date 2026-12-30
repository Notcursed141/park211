package com.dima.dashagift;

public record PhotoEntry(String id, String filename, String uploader, String uploadedAt) {

    public String getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public String getUploader() {
        return uploader;
    }

    public String getUploadedAt() {
        return uploadedAt;
    }
}
