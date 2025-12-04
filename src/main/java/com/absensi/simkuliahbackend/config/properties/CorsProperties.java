package com.absensi.simkuliahbackend.config.properties;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Builder
@ConfigurationProperties(prefix = "simkuliah.cors")
public record CorsProperties(
    @NotNull
    List<String> allowedOrigins
) {
}
