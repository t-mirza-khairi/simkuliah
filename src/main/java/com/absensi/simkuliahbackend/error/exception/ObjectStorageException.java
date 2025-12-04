package com.absensi.simkuliahbackend.error.exception;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import lombok.Getter;

import java.util.Map;

@Getter
public class ObjectStorageException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Map<String, Object> details;
    private final transient Object[] messageArgs;

    public ObjectStorageException(ErrorCode errorCode, Object... messageArgs) {
        this(errorCode, null, messageArgs);
    }

    public ObjectStorageException(ErrorCode errorCode, Map<String, Object> details, Object... messageArgs) {
        super(formatMessage(errorCode, messageArgs));
        this.errorCode = errorCode;
        this.details = details;
        this.messageArgs = messageArgs;
    }

    private static String formatMessage(ErrorCode errorCode, Object... messageArgs) {
        return String.format(errorCode.getMessage(), messageArgs);
    }
}
