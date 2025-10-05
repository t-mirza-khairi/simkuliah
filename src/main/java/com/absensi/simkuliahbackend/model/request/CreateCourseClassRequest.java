package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record CreateCourseClassRequest(
    @NotNull
    UUID courseId,
    @NotNull
    UUID lecturerId,
    @NotBlank
    String semester,
    @NotBlank
    String name
) implements Request {
}
