package com.devcors.javaacademy.lesson6.data.repository;

import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowedCarRepository extends CommonRepository<BorrowedCar, Integer> {

    Optional<BorrowedCar> findByUserIdAndCarId(Long userId, Integer carId);

    Optional<BorrowedCar> findByCarId(Integer carId);

    List<BorrowedCar> findAllByUserId(Long userId);
}
