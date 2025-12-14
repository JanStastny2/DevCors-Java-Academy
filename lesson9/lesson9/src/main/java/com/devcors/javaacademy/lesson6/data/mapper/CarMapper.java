package com.devcors.javaacademy.lesson6.data.mapper;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.dto.CarCreateDto;
import com.devcors.javaacademy.lesson6.data.entity.dto.CarResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {
    public CarResponseDto toCarResponse(Car car) {
        return CarResponseDto.builder()
                .id(car.getId())
                .brand(car.getBrand())
                .year(car.getYear())
                .color(car.getColor())
                .type(car.getType())
                .licencePlate(car.getLicencePlate())
                .build();
    }

    public Car toCarEntity(CarCreateDto carCreateDto) {
        return Car.builder()
                .brand(carCreateDto.getBrand())
                .year(carCreateDto.getYear())
                .color(carCreateDto.getColor())
                .type(carCreateDto.getType())
                .licencePlate(carCreateDto.getLicencePlate())
                .build();
    }

}
