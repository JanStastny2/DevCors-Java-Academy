package com.devcors.javaacademy.lesson6.service.impl;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.CarLocation;
import com.devcors.javaacademy.lesson6.data.mapper.CarMapper;
import com.devcors.javaacademy.lesson6.data.repository.CarRepository;
import com.devcors.javaacademy.lesson6.error.exception.ExternalServiceFail;
import com.devcors.javaacademy.lesson6.error.exception.ResourceNotFoundException;
import com.devcors.javaacademy.lesson6.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final WebClient webClient;

    @Override
    public Car findById(Integer id) {
        return carRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Car with id " + id + " not found"));
    }

    @Override
    public List<Car> findByBrand(String brand) {
        return carRepository.findAllByBrand(brand);
    }

    @Override
    public List<Car> findAll() {
        return carRepository.findAll();
    }

    @Override
    public Car create(Car car) {
        car.setId(null);
        return carRepository.save(car);
    }

    @Override
    public void delete(Integer id) {
        findById(id);
        carRepository.deleteById(id);
    }

    @Override
    public Car update(Integer id, Car car) {
        findById(id);
        car.setId(id);
        return carRepository.save(car);
    }

    @Override
    public List<CarLocation> getCarLocations(Integer carId) {
        findById(carId);
        return webClient
                .get()
                .uri("/gps/{carId}", carId)
                .retrieve()
                .bodyToFlux(CarLocation.class)
                .collectList()
                .onErrorMap(err -> new ExternalServiceFail("Gps Service Fail" + err.getMessage()))
                .block();
    }
}
