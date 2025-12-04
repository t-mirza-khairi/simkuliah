package com.absensi.simkuliahbackend.service;

import com.absensi.simkuliahbackend.config.properties.CloudProperties;
import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import com.absensi.simkuliahbackend.model.response.UploadImageResponse;
import com.absensi.simkuliahbackend.service.minio.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ImageService {

    private final CloudProperties cloudProperties;
    private final ObjectStorageService objectStorageService;

    public UploadImageResponse uploadImage(MultipartFile imageFile) {
        return Optional.ofNullable(imageFile)
            .filter(f -> !f.isEmpty())
            .map(this::processAndUploadFile)
            .orElseThrow(() -> new ApiException(ErrorCode.INVALID_BODY_REQUEST));
    }

    private UploadImageResponse processAndUploadFile(MultipartFile imageFile) {
        try {
            var bucketName = cloudProperties.s3().defaultBuckets().getFirst();
            var objectKey = objectStorageService.uploadImage(
                imageFile.getOriginalFilename(),
                imageFile.getBytes(),
                bucketName
            );

            var publicUrl = buildPublicUrl(bucketName, objectKey);

            return UploadImageResponse.builder()
                .publicUrl(publicUrl)
                .build();

        } catch (Exception e) {
            log.error("Failed to read for upload. File name {}", imageFile.getOriginalFilename(), e);
            throw new ApiException(ErrorCode.STR_GENERAL_STORAGE_FAILED);
        }
    }

    private String buildPublicUrl(String bucketName, String objectKey) {
        return String.format("%s/%s/%s",
            cloudProperties.s3().url() + ":" + cloudProperties.s3().port(),
            bucketName,
            objectKey
        );
    }
}
