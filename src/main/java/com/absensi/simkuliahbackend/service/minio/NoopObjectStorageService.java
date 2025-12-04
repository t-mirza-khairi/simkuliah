package com.absensi.simkuliahbackend.service.minio;

import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class NoopObjectStorageService implements ObjectStorageService {

    @Override
    public String uploadImage(String originalFileName, byte[] content, String bucketName) {
        return "NoopObjectStorageService";
    }

    @Override
    public void deleteFile(String fileName, String bucketName) {
        log.info("NoopObjectStorageService deleteFile");
    }

    @Override
    public InputStream getFileStream(String objectKey, String bucketName) {
        return null;
    }

    @Override
    public String preSignedUrl(String objectKey, String bucketName, Method method, int duration, TimeUnit timeUnit) {
        return "NoopObjectStorageService";
    }

    @Override
    public List<Item> listObjects(String bucketName) {
        return List.of();
    }
}
