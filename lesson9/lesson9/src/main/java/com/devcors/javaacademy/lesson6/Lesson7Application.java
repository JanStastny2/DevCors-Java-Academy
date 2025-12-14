package com.devcors.javaacademy.lesson6;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Lesson7Application {

    /**
     * Continue on your code from lesson8
     * Create new spring boot application GpsApplication, put it in separate folder than your project (lesson6)
     * hint you can use https://start.spring.io/ to generate new project
     * Spring Boot 3, Java 25, Maven
     * Create new entity CarLocation, which contains carId, latitude, longitude
     * Application listens to queue in RabbitMQ, expected input is CarLocation
     * Create docker-compose.yaml or Dockerfile in GpsApplication with RabbitMQ
     * When application receives message in this queue, it saves CarLocation to database
     * Create new endpoint in GpsApplication with path GET /gps/{carId}
     * Create new endpoint in existing CarController with path GET /cars/{id}/gps
     * This endpoint retrieves all coordinates, where car was located
     *
     */
    public static void main(String[] args) {
        SpringApplication.run(Lesson7Application.class, args);
    }

}
