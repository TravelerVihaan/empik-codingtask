package com.vihaan.empik.codingtask.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class CouponExceptionHandler {

    @ExceptionHandler(CouponNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCouponNotFoundException(CouponNotFoundException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getApiMessage());
    }

    @ExceptionHandler(CouponUsedException.class)
    public ResponseEntity<ErrorResponse> handleCouponUsedException(CouponUsedException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getApiMessage());
    }

    @ExceptionHandler(CouponUsedByUserException.class)
    public ResponseEntity<ErrorResponse> handleCouponUsedByUserException(CouponUsedByUserException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getApiMessage());
    }

    @ExceptionHandler(CouponCountryCodeException.class)
    public ResponseEntity<ErrorResponse> handleCouponCountryCodeException(CouponCountryCodeException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.FORBIDDEN, ex.getApiMessage());
    }

    @ExceptionHandler(InvalidCouponCountryCodeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCouponCountryCodeException(InvalidCouponCountryCodeException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getApiMessage());
    }

    @ExceptionHandler(InvalidCouponMaxUsagesException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCouponMaxUsagesException(InvalidCouponMaxUsagesException ex) {
        log.warn(ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getApiMessage());
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(ApplicationException ex) {
        log.error("Unexpected application error", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getApiMessage());
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String apiMessage) {
        ErrorResponse body = ErrorResponse.of(status.value(), status.getReasonPhrase(), apiMessage);
        return ResponseEntity.status(status).body(body);
    }
}
