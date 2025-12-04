package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import lombok.Builder;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ManagementUserResponse(
    UUID id,
    String fullName,
    String email,
    String identifierNumber,
    UserRoles roles,
    BigInteger phoneNumber,
    String profilePictureUrl,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) implements Response {
}
