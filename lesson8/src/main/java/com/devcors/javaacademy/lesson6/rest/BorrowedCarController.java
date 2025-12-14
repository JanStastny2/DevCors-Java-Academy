package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.data.entity.dto.BorrowedCarResponseDto;
import com.devcors.javaacademy.lesson6.data.mapper.BorrowedCarMapper;
import com.devcors.javaacademy.lesson6.service.BorrowedCarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/{userId}/car")
public class BorrowedCarController {

    private final BorrowedCarService borrowedCarService;
    private final BorrowedCarMapper borrowedCarMapper;

    @PutMapping("/borrow/{carId}")
    public ResponseEntity<Void> borrowCar(@PathVariable Long userId, @PathVariable Integer carId) {
        borrowedCarService.borrowCar(userId, carId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/return/{carId}")
    public ResponseEntity<Void> returnCar(@PathVariable Long userId, @PathVariable Integer carId) {
        borrowedCarService.returnCar(userId, carId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<BorrowedCarResponseDto>> getBorrowedCars(@PathVariable Long userId) {
        List<BorrowedCar> borrowedCars = borrowedCarService.getBorrowedCars(userId);
        List<BorrowedCarResponseDto> dtos = borrowedCars.stream()
                .map(borrowedCarMapper::toResponse)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
