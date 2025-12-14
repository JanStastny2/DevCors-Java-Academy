package com.devcors.javaacademy.lesson6.data.entity.dto;

import com.devcors.javaacademy.lesson6.data.entity.enums.CarColor;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarType;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class CarDto {

    private Short year;
    private String brand;
    private String licencePlate;
    private CarType type;
    private CarColor color;
}
