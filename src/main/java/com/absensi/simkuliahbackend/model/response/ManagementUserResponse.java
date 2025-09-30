package com.absensi.simkuliahbackend.model.response;

import com.absensi.simkuliahbackend.model.enums.UserRoles;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ManagementUserResponse(
    UUID id,
    String fullname,
    String email,
    String identifierNumber,
    UserRoles roles
) implements Response {
}
