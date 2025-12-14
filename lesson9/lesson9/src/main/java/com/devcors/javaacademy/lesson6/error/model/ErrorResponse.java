package com.devcors.javaacademy.lesson6.error.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

@Data
@Accessors(chain = true)
public class ErrorResponse {

    private String errorCode;
    private int status;
    private String message;
    private OffsetDateTime timestamp;
    private String path;

}
