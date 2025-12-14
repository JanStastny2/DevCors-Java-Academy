package com.devcors.javaacademy.lesson6.error.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CarAlreadyBorrowedException extends BaseException {

    private static final HttpStatus STATUS = HttpStatus.CONFLICT;
    private static final String DEFAULT_ERROR_CODE = "CAR_ALREADY_BORROWED";

    public CarAlreadyBorrowedException(String message) {
        super(STATUS, DEFAULT_ERROR_CODE, message);
    }
}
