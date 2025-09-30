package com.absensi.simkuliahbackend.config.properties;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "simkuliah.auth")
@Builder
public record AuthProperties(
    String redirectUrl
) {
}
