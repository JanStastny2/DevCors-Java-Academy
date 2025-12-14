package com.devcors.javaacademy.lesson6.rest;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.service.BorrowedCarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/{userId}/car")
public class BorrowedCarController {

    private final BorrowedCarService borrowedCarService;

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
    public ResponseEntity<List<BorrowedCar>> getBorrowedCars(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowedCarService.getBorrowedCars(userId));
    }
}
