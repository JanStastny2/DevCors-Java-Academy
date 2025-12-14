package com.devcors.javaacademy.lesson6.data.entity.dto;

import com.devcors.javaacademy.lesson6.data.entity.enums.CarColor;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarType;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Builder
@Accessors(chain = true)
public class CarResponseDto {
    private Integer id;
    private Short year;
    private String brand;
    private String licencePlate;
    private CarType type;
    private CarColor color;
}
