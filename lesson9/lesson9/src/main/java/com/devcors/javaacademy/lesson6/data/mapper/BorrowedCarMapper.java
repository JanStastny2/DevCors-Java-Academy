package com.devcors.javaacademy.lesson6.data.mapper;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.data.entity.dto.BorrowedCarResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BorrowedCarMapper {

    private final CarMapper carMapper;
    private final UserMapper userMapper;

    public BorrowedCarResponseDto toResponse(BorrowedCar borrowedCar) {
        return BorrowedCarResponseDto.builder()
                .id(borrowedCar.getId())
                .car(carMapper.toCarResponse(borrowedCar.getCar()))
                .user(userMapper.toResponseDto(borrowedCar.getUser()))
                .build();
    }

}
