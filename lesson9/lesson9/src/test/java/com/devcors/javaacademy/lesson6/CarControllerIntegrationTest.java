package com.devcors.javaacademy.lesson6;

import com.devcors.javaacademy.lesson6.data.entity.CarLocation;
import com.devcors.javaacademy.lesson6.data.entity.User;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarColor;
import com.devcors.javaacademy.lesson6.data.entity.enums.CarType;
import com.devcors.javaacademy.lesson6.data.entity.Car;
import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import com.devcors.javaacademy.lesson6.data.repository.CarRepository;
import com.devcors.javaacademy.lesson6.data.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.util.CollectionUtils;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockserver.model.HttpRequest.request;

@SpringBootTest(classes = Lesson7Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class CarControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;
    @Autowired
    private CarRepository carRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;

    private static final int PORT = 1080;
    private static ClientAndServer mockServer;

    @BeforeAll
    static void startServer() {
        mockServer = ClientAndServer.startClientAndServer(PORT);
    }

    @BeforeEach
    void setUp() {
        mockServer.reset();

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

        userRepository.save(USER_1);
        userRepository.save(USER_2);
    }

    @AfterAll
    static void stopServer() {
        mockServer.stop();
    }


    @AfterEach
    void afterEach() {
        carRepository.deleteAll();
        userRepository.deleteAll();
    }

    private static final String LICENCE_PLATE_1 = "4H44444";
    private static final String LICENCE_PLATE_2 = "5H55555";

    private static final String BRAND_1 = "BMW";
    private static final String BRAND_2 = "Audi";

    private static final short YEAR_1 = (short) 1999;
    private static final short YEAR_2 = (short) 2002;

    private static final Car CAR_1 = Car.builder()
            .brand(BRAND_1)
            .year(YEAR_1)
            .licencePlate(LICENCE_PLATE_1)
            .color(CarColor.BLACK)
            .type(CarType.HATCHBACK)
            .build();

    private static final Car CAR_2 = Car.builder()
            .brand(BRAND_2)
            .year(YEAR_2)
            .licencePlate(LICENCE_PLATE_2)
            .color(CarColor.PINK)
            .type(CarType.COMBI)
            .build();

    private String generateBasicAuthHeader(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    @Test
    void createCarShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        webTestClient.post()
                .uri(ub -> ub.path("/cars").build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(CAR_1)
                .exchange()
                .expectStatus()
                .isOk();

        List<Car> cars = carRepository.findAll();
        assertFalse(CollectionUtils.isEmpty(cars));
        assertEquals(1, cars.size());
        Car car = cars.get(0);

        assertEquals(BRAND_1, car.getBrand());
        assertEquals(YEAR_1, car.getYear());
        assertEquals(LICENCE_PLATE_1, car.getLicencePlate());
        assertEquals(CarColor.BLACK, car.getColor());
        assertEquals(CarType.HATCHBACK, car.getType());
    }

    @Test
    void updateCarShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Car savedCar = carRepository.save(CAR_1);
        Integer carId = savedCar.getId();

        //savedCar.setId(null);
        savedCar.setBrand(BRAND_2);
        webTestClient.put()
                .uri(ub -> ub.path("/cars/" + carId).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(savedCar)
                .exchange()
                .expectStatus()
                .isOk();

        Optional<Car> car = carRepository.findById(carId);
        assertTrue(car.isPresent());
        assertEquals(BRAND_2, car.get().getBrand());
    }

    @Test
    void updateCarByIdShouldReturnBadRequest() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Car savedCar = carRepository.save(CAR_1);

        webTestClient.put()
                .uri(ub -> ub.path("/cars/" + (savedCar.getId() + 1)).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(savedCar)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void updateCarByIdShouldReturnUnauthorized() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "wrongPassword");

        Car savedCar = carRepository.save(CAR_1);

        webTestClient.put()
                .uri(ub -> ub.path("/cars/" + (savedCar.getId() + 1)).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(savedCar)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    @Test
    void updateCarByIdShouldReturnForbidden() {
        String authHeader = generateBasicAuthHeader("user@test.com", "user123");

        Car savedCar = carRepository.save(CAR_1);

        webTestClient.put()
                .uri(ub -> ub.path("/cars/" + (savedCar.getId() + 1)).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(savedCar)
                .exchange()
                .expectStatus()
                .isForbidden();
    }

    @Test
    void getAllCarsShouldReturnOk() {

        carRepository.save(CAR_1);
        carRepository.save(CAR_2);

        List<Car> cars = webTestClient.get()
                .uri(ub -> ub.path("/cars").build())
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(Car.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(cars);
        assertEquals(2, cars.size());
    }

    @Test
    void getCarByIdShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");
        Car savedCar = carRepository.save(CAR_1);

        Car car = webTestClient.get()
                .uri(ub -> ub.path("/cars/" + savedCar.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Car.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(car);
        assertEquals(BRAND_1, car.getBrand());
    }

    @Test
    void getCarsByBrandShouldReturnOk() {
        carRepository.save(CAR_1);
        carRepository.save(CAR_2);

        List<Car> cars = webTestClient.get()
                .uri(ub -> ub.path("/cars/filter").queryParam("brandName", BRAND_1).build())
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(Car.class)
                .returnResult()
                .getResponseBody();

        assertFalse(CollectionUtils.isEmpty(cars));
        assertEquals(1, cars.size());
        assertEquals(LICENCE_PLATE_1, cars.get(0).getLicencePlate());
    }

    @Test
    void getCarByIdShouldReturnBadRequest() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");
        Car savedCar = carRepository.save(CAR_1);

        webTestClient.get()
                .uri(ub -> ub.path("/cars/" + (savedCar.getId() + 1)).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void deleteCarShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Car savedCar = carRepository.save(CAR_1);
        carRepository.save(CAR_2);

        webTestClient.delete()
                .uri(ub -> ub.path("/cars/" + savedCar.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk();

        List<Car> cars = carRepository.findAll();
        assertFalse(CollectionUtils.isEmpty(cars));
        assertEquals(1, cars.size());
        assertEquals(LICENCE_PLATE_2, cars.get(0).getLicencePlate());
    }

    //TODO test for car/gps endpoint
    @Test
    void getCarLocationsShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Car car1 = carRepository.save(CAR_1);
        Integer existingCarId = car1.getId();
        mockServer
                .when(request()
                        .withMethod("GET")
                        .withPath("/gps/" + existingCarId))
                .respond(HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]"));

        webTestClient.get()
                .uri("/cars/{carId}/gps", existingCarId)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(CarLocation.class)
                .value(list -> {
                    assertNotNull(list);
                    assertTrue(list.isEmpty());
                });
    }

    @Test
    void getCarLocations_ShouldReturnBadRequest_CarIdDoesNotExistInDb() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Integer nonExistingCarID = 999;

        webTestClient.get()
                .uri("/cars/{carId}/gps", nonExistingCarID)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void getCarLocations_ShouldReturnBadRequest_ExternalServiceFail() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        Car savedCar = carRepository.save(CAR_1);

        webTestClient.get()
                .uri("/cars/{carId}/gps", savedCar.getId())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isEqualTo(503);
    }

}
