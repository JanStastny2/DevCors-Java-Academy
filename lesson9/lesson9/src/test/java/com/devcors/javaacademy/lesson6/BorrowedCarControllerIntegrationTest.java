package com.devcors.javaacademy.lesson6;


import com.devcors.javaacademy.lesson6.data.entity.BorrowedCar;
import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.User;
import com.devcors.javaacademy.lesson6.data.entity.dto.BorrowedCarResponseDto;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarColor;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarType;
import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import com.devcors.javaacademy.lesson6.data.mapper.BorrowedCarMapper;
import com.devcors.javaacademy.lesson6.data.repository.BorrowedCarRepository;
import com.devcors.javaacademy.lesson6.data.repository.CarRepository;
import com.devcors.javaacademy.lesson6.data.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Base64;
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
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private BorrowedCarMapper borrowedCarMapper;

    private User savedUser1;
    private User savedUser2;
    private Car savedCar1;
    private Car savedCar2;

    @BeforeEach
    void beforeEach() {
        userRepository.deleteAll();
        User USER_1 = User.builder()
                .email("user@test.com")
                .firstname("user")
                .lastname("user")
                .address("address")
                .role(UserRole.USER)
                .password(passwordEncoder.encode("user123"))
                .build();

        User USER_2 = User.builder()
                .email("admin@test.com")
                .firstname("admin")
                .lastname("admin")
                .address("address")
                .role(UserRole.ADMIN)
                .password(passwordEncoder.encode("admin123"))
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
        savedUser1 = userRepository.save(USER_1);
        savedUser2 = userRepository.save(USER_2);

    }

    @AfterEach
    void afterEach() {
        borrowedCarRepository.deleteAll();
        carRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String generateBasicAuthHeader(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    @Test
    void borrowCarTestShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("user@test.com", "user123");


        webTestClient.put()
                .uri("/users/{userId}/car/borrow/{carId}", savedUser1.getId(), savedCar1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk();

        List<BorrowedCar> borrowedCars = borrowedCarRepository.findAll();
        assertEquals(1, borrowedCars.size());
        assertEquals(savedUser1.getId(), borrowedCars.get(0).getUser().getId());
        assertEquals(savedCar1.getId(), borrowedCars.get(0).getCar().getId());
    }

    @Test
    void borrowCarTestShouldReturnUnauthorized() {
        String authHeader = generateBasicAuthHeader("user@test.com", "wrongPassword");


        webTestClient.put()
                .uri("/users/{userId}/car/borrow/{carId}", savedUser1.getId(), savedCar1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    @Test
    void borrowCarTestShouldReturnCarAlreadyBorrowed() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser1);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/borrow/{carId}", savedUser1.getId(), savedCar1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isEqualTo(409);
    }

    @Test
    void returnCarTestShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser1);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", savedUser1.getId(), savedCar1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk();

        List<BorrowedCar> borrowedCars = borrowedCarRepository.findAll();
        assertEquals(0, borrowedCars.size());
    }

    @Test
    void returnCarTestShouldReturnUserResourceNotFound() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser1);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", Long.MAX_VALUE, savedCar1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void returnCarTestShouldReturnCarResourceNotFound() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        BorrowedCar borrowedCar = new BorrowedCar();
        borrowedCar.setUser(savedUser1);
        borrowedCar.setCar(savedCar1);
        borrowedCarRepository.save(borrowedCar);

        webTestClient.put()
                .uri("/users/{userId}/car/return/{carId}", savedUser1.getId(), Integer.MAX_VALUE)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void getAllBorrowedCarsTestShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        BorrowedCar borrow1 = new BorrowedCar();
        borrow1.setCar(savedCar1);
        borrow1.setUser(savedUser1);
        borrowedCarRepository.save(borrow1);

        BorrowedCar borrow2 = new BorrowedCar();
        borrow2.setCar(savedCar2);
        borrow2.setUser(savedUser1);
        borrowedCarRepository.save(borrow2);

        List<BorrowedCarResponseDto> borrows = webTestClient.get()
                .uri("/users/{userID}/car", savedUser1.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(BorrowedCarResponseDto.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(borrows);
        assertEquals(2, borrows.size());
        assertTrue(borrows.contains(borrowedCarMapper.toResponse(borrow1)));
        assertTrue(borrows.contains(borrowedCarMapper.toResponse(borrow2)));

    }
}
