package com.devcors.javaacademy.lesson6.service;

import com.devcors.javaacademy.lesson6.data.entity.Car;

import java.util.List;
import java.util.Optional;

public interface CarService {

    Optional<Car> findById(Integer id);

    List<Car> findAll();
}
