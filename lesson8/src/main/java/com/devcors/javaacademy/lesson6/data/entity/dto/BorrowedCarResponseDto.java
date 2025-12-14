package com.devcors.javaacademy.lesson6.data.entity.dto;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Builder
@Accessors(chain = true)
public class BorrowedCarResponseDto {
    private Integer id;
    private CarResponseDto car;
    private UserResponseDto user;
}
