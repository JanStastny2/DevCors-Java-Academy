package com.devcors.javaacademy.lesson6.service.impl;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.data.repository.BorrowedCarRepository;
import com.devcors.javaacademy.lesson6.error.exception.CarAlreadyBorrowedException;
import com.devcors.javaacademy.lesson6.error.exception.ResourceNotFoundException;
import com.devcors.javaacademy.lesson6.service.BorrowedCarService;
import com.devcors.javaacademy.lesson6.service.CarService;
import com.devcors.javaacademy.lesson6.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class BorrowedCarServiceImpl implements BorrowedCarService {

    private final BorrowedCarRepository borrowedCarRepository;
    private final CarService carService;
    private final UserService userService;

    @Override
    public void returnCar(Long userId, Integer carId) {
        var borrowedCar = borrowedCarRepository.findByUserIdAndCarId(userId, carId);
        borrowedCarRepository.delete(borrowedCar.orElseThrow(() ->
                new ResourceNotFoundException("Car is not borrowed")));
    }

    @Override
    public void borrowCar(Long userId, Integer carId) {
        if (borrowedCarRepository.findByCarId(carId).isPresent()) {
            throw new CarAlreadyBorrowedException("Car " + carId + " is already borrowed.");
        }
        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setCar(carService.findById(carId));
        borrowedCar.setUser(userService.findById(userId));

        borrowedCarRepository.save(borrowedCar);
    }


    @Override
    public List<BorrowedCar> getBorrowedCars(Long userId) {
        return borrowedCarRepository
                .findAllByUserId(userService.findById(userId).getId());
    }
}
