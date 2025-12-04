package com.absensi.simkuliahbackend.model.request;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record EnrollmentRequest(
    @NotNull
    List<UUID> courseClassId
) implements Request {
}
