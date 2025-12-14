package com.devcors.javaacademy.lesson6.error.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResourceNotFoundException extends BaseException {

    private static final HttpStatus STATUS = HttpStatus.BAD_REQUEST;
    private static final String DEFAULT_ERROR_CODE = "RESOURCE_NOT_FOUND";

    public ResourceNotFoundException(String message) {
        super(STATUS, DEFAULT_ERROR_CODE, message);
    }

}
