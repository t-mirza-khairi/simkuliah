package com.absensi.simkuliahbackend.model.request;

import lombok.Builder;

@Builder
public record updateLateToleranceRequest(
    int lateToleranceMinutes
) implements Request {
}
