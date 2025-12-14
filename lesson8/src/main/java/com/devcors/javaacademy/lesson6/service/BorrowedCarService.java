package com.devcors.javaacademy.lesson6.service;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;

import java.util.List;

public interface BorrowedCarService {
    void returnCar(Long userId, Integer carId);

    void borrowCar(Long userId, Integer carId);

    List<BorrowedCar> getBorrowedCars(Long userId);
}
