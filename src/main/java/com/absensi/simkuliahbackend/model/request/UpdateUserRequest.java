package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import lombok.Builder;

import java.math.BigInteger;

@Builder
public record UpdateUserRequest(
    String fullName,
    String identifierNumber,
    BigInteger phoneNumber
) implements Request {
}
