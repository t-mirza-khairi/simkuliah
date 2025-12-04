package com.absensi.simkuliahbackend.service.minio;

import io.minio.http.Method;
import io.minio.messages.Item;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

public interface ObjectStorageService {

    String uploadImage(String originalFileName, byte[] content, String bucketName);
    void deleteFile(String fileName, String bucketName);
    InputStream getFileStream(String objectKey, String bucketName);
    String preSignedUrl(
        String objectKey,
        String bucketName,
        Method method,
        int duration,
        TimeUnit timeUnit
    );
    List<Item> listObjects(String bucketName);
}
