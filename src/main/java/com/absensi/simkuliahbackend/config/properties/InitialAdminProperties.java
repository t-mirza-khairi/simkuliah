package com.absensi.simkuliahbackend.config.properties;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigInteger;

@Builder
@ConfigurationProperties(prefix = "simkuliah.initial-user")
@Validated
public record InitialAdminProperties(
    String fullName,
    String identifierNumber,
    String email,
    String password,
    BigInteger phoneNumber
) {
}
