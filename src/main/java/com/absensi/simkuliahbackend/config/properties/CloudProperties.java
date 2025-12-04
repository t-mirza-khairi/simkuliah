package com.absensi.simkuliahbackend.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@ConfigurationProperties(prefix = "simkuliah.cloud")
@Validated
public record CloudProperties(
    @NotNull
    Credentials credentials,
    @NotNull
    S3 s3,
    boolean enabled
) {
    public record Credentials(
        @NotBlank
        String accessKey,
        String secretKey
    ){}

    public record S3(
        @NotBlank
        String url,
        boolean secure,
        int port,
        @DefaultValue("[]")List<String>allowedBuckets,
        @DefaultValue("[]") List<String> allowedContentTypes,
        @DefaultValue("[]") List<String> defaultBuckets,
        long maxFileSize,
        boolean pathStyleAccess
        ){}
}
