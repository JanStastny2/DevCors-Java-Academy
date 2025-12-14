package com.devcors.javaacademy.lesson6.data.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CarLocation {

    private Long id;
    private Integer carId;
    private Integer longitude;
    private Integer latitude;
    private LocalDateTime dateTime;
}

