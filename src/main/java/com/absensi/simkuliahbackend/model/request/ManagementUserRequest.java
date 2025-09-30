package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigInteger;

@Builder
public record ManagementUserRequest(
    @NotBlank
    String fullName,
    @NotBlank
    String email,
    @NotNull
    BigInteger phoneNumber,
    @NotBlank
    String password,
    @NotBlank
    String identifierNumber,
    @NotNull
    UserRoles roles
) implements Request {
}
