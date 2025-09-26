package com.absensi.simkuliahbackend.security.properties;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Builder
@ConfigurationProperties(prefix = "simkuliah.jwt")
public record JwtProperties(
    String secretKey,
    Duration jwtExpiration,
    Duration refreshExpiration
) {
}
