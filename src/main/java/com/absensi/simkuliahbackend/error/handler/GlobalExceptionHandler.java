package com.absensi.simkuliahbackend.error.handler;

import com.absensi.simkuliahbackend.error.ErrorResponse;
import com.absensi.simkuliahbackend.error.enums.ErrorCode;
import com.absensi.simkuliahbackend.error.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, HttpServletRequest request){
        log.error("ApiException: {}", ex.getMessage());
        return buildResponse(ex.getErrorCode(), ex.getMessage(), request);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabledException(DisabledException ex, HttpServletRequest request){
        return buildResponse(ErrorCode.AUTH_INVALID_ACTIVATION_TOKEN, "Akun anda belum aktivasi. Silahkan cek email atau resend otp.", request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(ErrorCode errorCode, String message, HttpServletRequest request){
        var errorResponse = ErrorResponse.builder()
            .code(errorCode.getCode())
            .message(message)
            .path(request.getRequestURI())
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity
            .status(errorCode.getHttpStatus())
            .body(errorResponse);
    }
}
