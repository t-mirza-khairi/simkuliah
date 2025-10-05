package com.absensi.simkuliahbackend.model.request;

import lombok.Builder;
import org.apache.catalina.authenticator.SavedRequest;

import java.util.UUID;

@Builder
public record UpdateCourseClassRequest(
    UUID lecturerId,
    String semester,
    String name
) implements Request {
}
