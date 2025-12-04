package com.absensi.simkuliahbackend.scheduler.info;

import lombok.Builder;

@Builder
public record TimerInfo(
    int totalFireCount,
    boolean runForever,
    long repeatIntervalMs,
    long initialOffsetMs,
    String callbackData
) {
}
