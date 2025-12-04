package com.absensi.simkuliahbackend.service.minio;

import com.absensi.simkuliahbackend.config.properties.CloudProperties;
import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ObjectStorageException;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.http.Method;
import io.minio.messages.Item;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
public class MinioService implements ObjectStorageService {

    private final MinioClient minioClient;
    private final CloudProperties cloudProperties;

    @PostConstruct
    public void init() {
        initializeDefaultBuckets();
    }

    public void initializeDefaultBuckets() {
        cloudProperties.s3().defaultBuckets().forEach(this::createBucketIfNotExists);
    }

    @SneakyThrows
    private void createBucketIfNotExists(String bucketName) {
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            log.info("Creating bucket {}", bucketName);
        }
    }


    @Override
    public String uploadImage(String originalFileName, byte[] content, String bucketName) {
        validateBucket(bucketName);
        validateFileName(content.length);

        var objectKey = generateObjectKey(originalFileName);
        var contentType = detectContentType(originalFileName);

        try (InputStream inputStream = new ByteArrayInputStream(content)) {
            putObject(bucketName, objectKey, inputStream, content.length, contentType);
            log.info("Uploaded {} to bucket {}", objectKey, bucketName);
            return objectKey;
        } catch (IOException e) {
            log.error("Failed to upload file {} to bucket {}", objectKey, bucketName, e);
            throw new ObjectStorageException(ErrorCode.STR_FAILED_FILE_UPLOAD);
        }
    }

    @Override
    public void deleteFile(String fileName, String bucketName) {
        validateBucket(bucketName);
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                .object(fileName)
                .bucket(bucketName)
                .build());
            log.info("Deleted file {} from bucket {}", fileName, bucketName);
        } catch (Exception e) {
            throw new ObjectStorageException(ErrorCode.STR_FAILED_FILE_DELETED);
        }
    }

    @Override
    public InputStream getFileStream(String objectKey, String bucketName) {
        validateBucket(bucketName);
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                .object(objectKey)
                .bucket(bucketName)
                .build());
        } catch (Exception e) {
            throw new ObjectStorageException(ErrorCode.STR_FAILED_FILE_GET);
        }
    }

    @Override
    public String preSignedUrl(String objectKey, String bucketName, Method method, int duration, TimeUnit timeUnit) {
        validateBucket(bucketName);
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .bucket(bucketName)
                .object(objectKey)
                .method(method)
                .expiry(duration, timeUnit)
                .build());
        } catch (Exception e) {
            throw new ObjectStorageException(ErrorCode.STR_FAILED_GET_PRESIGNED_URL);
        }
    }

    @Override
    public List<Item> listObjects(String bucketName) {
        List<Item> items = new ArrayList<>();
        try {
            var results = minioClient.listObjects(
                ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .build()
            );
            for (var result : results) {
                items.add(result.get());
            }
            return items;
        } catch (Exception e){
            log.error("Failed to list objects in bucket {}", bucketName, e);
            return List.of();
        }
    }

    private void putObject(String bucketName, String objectKey, InputStream inputStream, long size, String contentType) {
        try {
            minioClient.putObject(
                PutObjectArgs.builder()
                    .contentType(contentType)
                    .stream(inputStream, size, -1)
                    .object(objectKey)
                    .bucket(bucketName)
                    .build()
            );
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new ObjectStorageException(ErrorCode.STR_GENERAL_STORAGE_FAILED);
        }
    }


    private String generateObjectKey(String originalFileName) {
        String sanitizedFileName = originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_");
        return UUID.randomUUID() + "_" + sanitizedFileName;
    }

    private String detectContentType(String fileName) {
        String contentType = null;
        try {
            contentType = Files.probeContentType(Paths.get(fileName));
        } catch (IOException ignored) {
        }

        return Optional.ofNullable(contentType)
            .filter(cloudProperties.s3().allowedContentTypes()::contains)
            .orElseThrow(() -> new ObjectStorageException(ErrorCode.STR_INVALID_CONTENT_TYPE));
    }

    private void validateBucket(String bucketName) {
        if (!cloudProperties.s3().defaultBuckets().contains(bucketName)) {
            throw new ObjectStorageException(ErrorCode.STR_BUCKET_NOT_ALLOWED);
        }
    }

    private void validateFileName(long size) {
        if (size > cloudProperties.s3().maxFileSize()) {
            throw new ObjectStorageException(ErrorCode.STR_FILE_SIZE_TO_LARGE);
        }
    }
}
