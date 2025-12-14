package com.devcors.javaacademy.lesson6;


import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.User;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarColor;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarType;
import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import com.devcors.javaacademy.lesson6.data.repository.BorrowedCarRepository;
import com.devcors.javaacademy.lesson6.data.repository.CarRepository;
import com.devcors.javaacademy.lesson6.data.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Lesson7Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
public class BorrowedCarControllerIntegrationTest {

    @Autowired
    private BorrowedCarRepository borrowedCarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private WebTestClient webTestClient;

    private User savedUser;
    private Car savedCar1;
    private Car savedCar2;



    @BeforeEach
    void beforeEach() {
        User USER_1 = User.builder()
                .email("test@email.com")
                .firstname("Firstname")
                .lastname("LastName")
                .role(UserRole.USER)
                .build();

        Car CAR_1 = Car.builder()
                 .brand("Skoda")
                .year((short) 2020)
                .licencePlate("123 ABCD")
                .color(CarColor.RED)
                .type(CarType.HATCHBACK)
                .build();

        Car CAR_2 = Car.builder()
                .brand("Citroen")
                .year((short) 2024)
                .licencePlate("456 EFGH")
                .color(CarColor.WHITE)
                .type(CarType.SUV)
                .build();

        savedCar1 = carRepository.save(CAR_1);
        savedCar2 =  carRepository.save(CAR_2);
        savedUser = userRepository.save(USER_1);
    }

    @AfterEach
    void afterEach() {
        borrowedCarRepository.deleteAll();
        carRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void borrowCarTestShouldReturnOk() {
        webTestClient.put()
                .uri("/users/{userId}/car/borrow/{carId}", savedUser.getId(), savedCar1.getId())
                .exchange()
                .expectStatus()
                .isOk();

        List<BorrowedCar> borrowedCars = borrowedCarRepository.findAll();
        assertEquals(1, borrowedCars.size());
        assertEquals(savedUser.getId(), borrowedCars.get(0).getUser().getId());
        assertEquals(savedCar1.getId(), borrowedCars.get(0).getCar().getId());
    }

    @Test
    void borrowCarTestShouldReturnCarAlreadyBorrowed() {
        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/borrow/{carId}", savedUser.getId(), savedCar1.getId())
                .exchange()
                .expectStatus()
                .isEqualTo(409);
    }

    @Test
    void returnCarTestShouldReturnOk() {
        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", savedUser.getId(), savedCar1.getId())
                .exchange()
                .expectStatus()
                .isOk();

        List<BorrowedCar> borrowedCars = borrowedCarRepository.findAll();
        assertEquals(0, borrowedCars.size());
    }

    @Test
    void returnCarTestShouldReturnUserResourceNotFound() {
        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", Long.MAX_VALUE, savedCar1.getId())
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void returnCarTestShouldReturnCarResourceNotFound() {
        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", savedUser.getId(), Integer.MAX_VALUE)
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void getAllBorrowedCarsTestShouldReturnOk() {
        BorrowedCar borrow1 = new BorrowedCar();
        borrow1.setCar(savedCar1);
        borrow1.setUser(savedUser);
        borrowedCarRepository.save(borrow1);

        BorrowedCar borrow2 = new BorrowedCar();
        borrow2.setCar(savedCar2);
        borrow2.setUser(savedUser);
        borrowedCarRepository.save(borrow2);

        List<BorrowedCar> borrows = webTestClient.get()
                .uri("/users/{userID}/car", savedUser.getId())
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(BorrowedCar.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(borrows);
        assertEquals(2, borrows.size());
        assertTrue(borrows.contains(borrow1));
        assertTrue(borrows.contains(borrow2));
    }
}
