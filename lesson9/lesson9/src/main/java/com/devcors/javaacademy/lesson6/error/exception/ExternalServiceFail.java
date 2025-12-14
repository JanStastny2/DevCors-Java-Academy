package com.devcors.javaacademy.lesson6.error.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ExternalServiceFail extends BaseException {

    private static final HttpStatus STATUS = HttpStatus.SERVICE_UNAVAILABLE;
    private static final String DEFAULT_ERROR_CODE = "EXTERNAL_SERVICE_UNAVAILABLE";

    public ExternalServiceFail(String message) {
        super(STATUS, DEFAULT_ERROR_CODE, message);
    }
}
