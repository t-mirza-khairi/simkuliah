package com.absensi.simkuliahbackend.error.exception;

import com.absensi.simkuliahbackend.error.enums.ErrorCode;

public class InvalidRefreshTokenException extends ApiException{

    private final Reason failureReason;

    public InvalidRefreshTokenException(Reason reason, String message){
        super(ErrorCode.AUTH_INVALID_REFRESH_TOKEN, message);
        this.failureReason = reason;
    }

    public enum Reason{
        EXPIRED,
        VERIFIER_MISMATCH
    }
}
