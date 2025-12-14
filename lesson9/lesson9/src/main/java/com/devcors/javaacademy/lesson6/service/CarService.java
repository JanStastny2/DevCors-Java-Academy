package com.devcors.javaacademy.lesson6.service;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.CarLocation;

import java.util.List;
import java.util.Optional;

public interface CarService {

    Car findById(Integer id);

    List<Car> findByBrand(String brand);

    List<Car> findAll();

    Car create(Car car);

    void delete(Integer id);

    Car update(Integer id, Car car);

    List<CarLocation> getCarLocations(Integer carId);

}
