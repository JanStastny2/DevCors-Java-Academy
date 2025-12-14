package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.CarLocation;
import com.devcors.javaacademy.lesson6.data.entity.dto.CarCreateDto;
import com.devcors.javaacademy.lesson6.data.entity.dto.CarResponseDto;
import com.devcors.javaacademy.lesson6.data.mapper.CarMapper;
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
    private final CarMapper carMapper;

    @GetMapping("/{carId}/gps")
    public ResponseEntity<List<CarLocation>> getCarLocations(@PathVariable Integer carId) {
        List<CarLocation> locations = carService.getCarLocations(carId);
        return ResponseEntity.ok(locations);
    }

    @GetMapping()
    public ResponseEntity<List<CarResponseDto>> getCars() {
        List<Car> cars = carService.findAll();
        List<CarResponseDto> carResponseDtos = cars.stream()
                .map(carMapper::toCarResponse)
                .toList();
        return ResponseEntity.ok(carResponseDtos);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<CarResponseDto>> filterCarsByBrand(
            @RequestParam String brandName) {
        List<Car> cars = carService.findByBrand(brandName);
        List<CarResponseDto> carResponseDtos = cars.stream()
                .map(carMapper::toCarResponse)
                .toList();
        return ResponseEntity.ok(carResponseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarResponseDto> getCar(@PathVariable Integer id) {
        Car car = carService.findById(id);
        return ResponseEntity.ok(carMapper.toCarResponse(car));
    }

    @PostMapping
    public ResponseEntity<CarResponseDto> addCar(@RequestBody CarCreateDto carCreateDto) {
        Car car = carMapper.toCarEntity(carCreateDto);
        Car savedCar = carService.create(car);
        return ResponseEntity.ok(carMapper.toCarResponse(savedCar));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarResponseDto> updateCar(@PathVariable Integer id,
                                         @RequestBody CarCreateDto carCreateDto) {

        Car savedCar = carService.update(id, carMapper.toCarEntity(carCreateDto));
        return ResponseEntity.ok(carMapper.toCarResponse(savedCar));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Integer id) {
        carService.delete(id);
        return ResponseEntity.ok().build();
    }


}
