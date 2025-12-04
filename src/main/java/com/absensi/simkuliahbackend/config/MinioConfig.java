package com.absensi.simkuliahbackend.config;

import com.absensi.simkuliahbackend.config.properties.CloudProperties;
import com.absensi.simkuliahbackend.service.minio.MinioService;
import com.absensi.simkuliahbackend.service.minio.NoopObjectStorageService;
import com.absensi.simkuliahbackend.service.minio.ObjectStorageService;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@Slf4j
@EnableConfigurationProperties(CloudProperties.class)
public class MinioConfig {

    private final CloudProperties cloudProperties;

    @Bean
    @ConditionalOnProperty(prefix = "simkuliah.cloud", name = "enabled", havingValue = "true")
    public MinioClient minioClient() {
        log.info("MinIO configuration is enabled. Creating MinioClient bean.");
        return MinioClient.builder()
            .credentials(cloudProperties.credentials().accessKey(), cloudProperties.credentials().secretKey())
            .endpoint(cloudProperties.s3().url(), cloudProperties.s3().port(), cloudProperties.s3().secure())
            .build();
    }

    @Bean
    public ObjectStorageService objectStorageService(Optional<MinioClient> minioClientOpt) {
        return minioClientOpt
            .map(minioClient -> {
                log.info("MinioClient found in context. Using MinioService.");
                return (ObjectStorageService) new MinioService(minioClient, cloudProperties);
            })
            .orElseGet(() -> {
                log.warn("MinioClient not found. Falling back to NoopObjectStorageService.");
                return new NoopObjectStorageService();
            });
    }
}
