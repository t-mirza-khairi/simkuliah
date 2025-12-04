package com.absensi.simkuliahbackend.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record UpdateCourseRequest(
    String courseName,
    String description,
    Short credits
) implements Request {
}
