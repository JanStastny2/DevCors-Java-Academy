package com.devcors.javaacademy.lesson6;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Lesson7Application {

    /**
     * Enable spring web security
     * Create SecurityFilterChain bean
     * Create PasswordEncoder bean
     * Implement UserDetails on User entity
     * Create UserDetailServiceImpl and implement UserDetailsService bean
     * Create first user with ADMIN role in @PostConstruct method
     * Let GET /cars and GET /cars/filter endpoints public
     * All other car endpoints protect with ADMIN role
     * All user endpoints protect with ADMIN and USER roles
     * Update your tests
     */
    public static void main(String[] args) {
        SpringApplication.run(Lesson7Application.class, args);
    }

}
