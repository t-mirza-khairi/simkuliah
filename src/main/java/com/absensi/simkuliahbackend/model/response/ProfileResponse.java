package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import lombok.Builder;

import java.math.BigInteger;

@Builder
public record ProfileResponse(
    String fullName,
    String identifierNumber,
    String email,
    BigInteger phoneNumber,
    UserRoles roles,
    String profilePictureUrl
) implements Response {
}
