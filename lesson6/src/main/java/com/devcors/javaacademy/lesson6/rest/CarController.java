package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.service.impl.CarServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/cars")
@RestController
public class CarController {

    private final CarServiceImpl carService;

    @GetMapping()
    public ResponseEntity<List<Car>> getCars() {
        return ResponseEntity.status(200).body(carService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Car> getCar(@PathVariable Integer id) {
        var car = carService.findById(id);
        return car.map(value ->
                ResponseEntity.status(200).body(value)).orElseGet(() ->
                ResponseEntity.status(404).build());
    }
}
