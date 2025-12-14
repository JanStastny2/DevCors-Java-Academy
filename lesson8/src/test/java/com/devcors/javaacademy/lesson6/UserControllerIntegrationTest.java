package com.devcors.javaacademy.lesson6;

import com.devcors.javaacademy.lesson6.data.entity.dto.UserCreateDto;
import com.devcors.javaacademy.lesson6.data.entity.dto.UserResponseDto;
import com.devcors.javaacademy.lesson6.data.entity.enums.UserRole;
import com.devcors.javaacademy.lesson6.data.entity.User;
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
import org.springframework.util.CollectionUtils;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = Lesson7Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class UserControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;


    private User testUser1;
    private User testUser2;
    private User testUser3;

    @BeforeEach
    void setUp() {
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

        User USER_3 = User.builder()
                .email("user3@test.com")
                .firstname("test3")
                .lastname("test3")
                .address("test3")
                .role(UserRole.USER)
                .password(passwordEncoder.encode("test123"))
                .build();

        testUser1 = userRepository.save(USER_1);
        testUser2 = userRepository.save(USER_2);
        testUser3 = USER_3;
    }

    @AfterEach
    void afterEach() {
        userRepository.deleteAll();
    }

    private String generateBasicAuthHeader(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }


    @Test
    void createUserShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("user@test.com", "user123");

        UserCreateDto newUser = UserCreateDto.builder()
                .email("test@test.com")
                .firstname("test")
                .lastname("test")
                .address("test")
                .role(UserRole.USER)
                .password("test123")
                .build();

        webTestClient.post()
                .uri(ub -> ub.path("/users").build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(newUser)
                .exchange()
                .expectStatus()
                .isOk();

        Optional<User> dbUser = userRepository.findByEmail("test@test.com");
        assertTrue(dbUser.isPresent());
        assertEquals("test", dbUser.get().getFirstname());
        assertTrue(passwordEncoder.matches("test123", dbUser.get().getPassword()));
    }

    @Test
    void updateUserShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        UserCreateDto updateUser = UserCreateDto.builder()
                .email("update@test.com")
                .firstname("update")
                .lastname("update")
                .address("update")
                .role(UserRole.USER)
                .password("update123")
                .build();


        webTestClient.put()
                .uri(ub -> ub.path("/users/" + testUser1.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(updateUser)
                .exchange()
                .expectStatus()
                .isOk();

        Optional<User> user = userRepository.findById(testUser1.getId());

        assertTrue(user.isPresent());
        assertEquals(updateUser.getEmail(), user.get().getEmail());
        assertEquals(updateUser.getFirstname(), user.get().getFirstname());
        assertEquals(updateUser.getLastname(), user.get().getLastname());
        assertEquals(updateUser.getRole(), user.get().getRole());
        assertEquals(updateUser.getAddress(), user.get().getAddress());
    }

    @Test
    void updateUserByIdShouldReturnBadRequest() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        UserCreateDto updateUser = UserCreateDto.builder()
                .email("update@test.com")
                .firstname("update")
                .lastname("update")
                .address("update")
                .role(UserRole.USER)
                .password("update123")
                .build();


        webTestClient.put()
                .uri(ub -> ub.path("/users/" + Long.MAX_VALUE).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(updateUser)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void getAllUsersShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        List<UserResponseDto> users = webTestClient.get()
                .uri(ub -> ub.path("/users").build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(UserResponseDto.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(users);
        assertEquals(2, users.size());
    }

    @Test
    void getUserByIdShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        User savedUser = userRepository.save(testUser3);

        UserResponseDto user = webTestClient.get()
                .uri(ub -> ub.path("/users/" + savedUser.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(UserResponseDto.class)
                .returnResult()
                .getResponseBody();

        assertNotNull(user);
        assertEquals(testUser3.getAddress(), user.getAddress());
        assertEquals(testUser3.getRole(), user.getRole());
        assertEquals(testUser3.getEmail(), user.getEmail());
    }

    @Test
    void getUserByIdShouldReturnUnauthorized() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "wrongPassword");

        User savedUser = userRepository.save(testUser3);

        webTestClient.get()
                .uri(ub -> ub.path("/users/" + savedUser.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    @Test
    void getUserByIdShouldReturnBadRequest() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");

        webTestClient.get()
                .uri(ub -> ub.path("/users/" + Long.MAX_VALUE).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isBadRequest();
    }

    @Test
    void deleteUserShouldReturnOk() {
        String authHeader = generateBasicAuthHeader("admin@test.com", "admin123");
        User savedUser = userRepository.save(testUser3);

        webTestClient.delete()
                .uri(ub -> ub.path("/users/" + savedUser.getId()).build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .exchange()
                .expectStatus()
                .isOk();

        List<User> users = userRepository.findAll();
        assertFalse(CollectionUtils.isEmpty(users));
        assertTrue(userRepository.findById(savedUser.getId()).isEmpty());
        assertTrue(userRepository.findById(testUser2.getId()).isPresent());
    }
}
