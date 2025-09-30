package com.absensi.simkuliahbackend.config.properties;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "simkuliah.email")
@Validated
@Builder
public record EmailProperties(
    String senderAddress,
    String applicationName,
    String applicationUrl,
    String supportEmail
) {
}
