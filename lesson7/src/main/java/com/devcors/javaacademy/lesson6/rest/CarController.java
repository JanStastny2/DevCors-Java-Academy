package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.dto.CarDto;
import com.devcors.javaacademy.lesson6.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/cars")
@RestController
public class CarController {

    private final CarService carService;

    @GetMapping()
    public ResponseEntity<List<Car>> getCars() {
        return ResponseEntity.ok().body(carService.findAll());
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Car>> filterCarsByBrand(
            @RequestParam String brandName) {
        return ResponseEntity.ok().body(carService.findByBrand(brandName));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Car> getCar(@PathVariable Integer id) {
        return ResponseEntity.ok(carService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Car> addCar(@RequestBody CarDto carDto) {
        Car car = Car.builder()
                .year(carDto.getYear())
                .brand(carDto.getBrand())
                .licencePlate(carDto.getLicencePlate())
                .type(carDto.getType())
                .color(carDto.getColor())
                .build();
        return ResponseEntity.ok(carService.create(car));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Car> updateCar(
            @PathVariable Integer id,
            @RequestBody CarDto carDto) {

        Car car = Car.builder()
                .year(carDto.getYear())
                .brand(carDto.getBrand())
                .licencePlate(carDto.getLicencePlate())
                .type(carDto.getType())
                .color(carDto.getColor())
                .build();
        return ResponseEntity.ok(carService.update(id, car));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Car> deleteCar(@PathVariable Integer id) {
        carService.delete(id);
        return ResponseEntity.ok().build();
    }


}
