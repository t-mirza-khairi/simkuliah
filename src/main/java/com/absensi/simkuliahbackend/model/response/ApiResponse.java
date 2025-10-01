package com.absensi.simkuliahbackend.model.response;

import lombok.Builder;

@Builder
public record ApiResponse<T>(
    String message,
    T data
) implements Response {
}
