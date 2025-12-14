package devcors.com.GpsApplication;

import devcors.com.GpsApplication.config.RabbitConfig;
import devcors.com.GpsApplication.data.CarLocation;
import devcors.com.GpsApplication.data.repository.CarLocationRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.HttpResponse;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockserver.model.HttpRequest.request;


@SpringBootTest(classes = GpsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
public class CarLocationControllerIntegrationTest {

    private static final int PORT = 1080;
    private static ClientAndServer mockServer;

    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private CarLocationRepository carLocationRepository;
    @Autowired
    private WebTestClient webTestClient;

    @BeforeAll
    static void startServer() {
        mockServer = ClientAndServer.startClientAndServer(PORT);
    }

    @AfterAll
    static void stopServer() {
        mockServer.stop();
    }

    @BeforeEach
    void init() {
        mockServer.reset();
        carLocationRepository.deleteAll();
    }

    @Test
    void testConsumer_LocationSaved_SuccessCase() throws InterruptedException {
        Long existingCarId = 1L;
        CarLocation testLocation = new CarLocation(null, existingCarId, 48.9, 16.0, LocalDateTime.now());
        mockServer
                .when(request()
                        .withMethod("GET")
                        .withPath("/api/cars/" + existingCarId ))
                .respond(HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{}"));

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_NAME,
                RabbitConfig.ROUTING_KEY,
                testLocation
        );

        TimeUnit.MILLISECONDS.sleep(500);

        webTestClient.get()
                .uri("/gps/{carId}", existingCarId)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(CarLocation.class)
                .hasSize(1)
                .value(list -> {
                    CarLocation savedLocation = list.get(0);
                    assertThat(savedLocation.getCarId()).isEqualTo(existingCarId);
                    assertThat(savedLocation.getLatitude()).isEqualTo(48.9);
                    assertThat(savedLocation.getLongitude()).isEqualTo(16.0);
                    assertThat(savedLocation.getId()).isNotNull();
                });

        List<CarLocation> savedInDb = carLocationRepository.findAllByCarId(existingCarId);
        assertThat(savedInDb).hasSize(1);
        assertThat(savedInDb.get(0).getLatitude()).isEqualTo(48.9);    }

    @Test
    void testConsumer_NonExistingCarIdCase() throws InterruptedException {
        Long nonExistCarId = 999L;
        CarLocation testLocation = new CarLocation(null, nonExistCarId, 50.0, 16.0, LocalDateTime.now());
        mockServer
                .when(request()
                        .withMethod("GET")
                        .withPath("/api/cars/" + nonExistCarId ))
                .respond(HttpResponse.response()
                        .withStatusCode(400));

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_NAME,
                RabbitConfig.ROUTING_KEY,
                testLocation
        );

        TimeUnit.MILLISECONDS.sleep(500);

        List<CarLocation> locations = carLocationRepository.findAllByCarId(nonExistCarId);
        assertThat(locations).isEmpty();

    }
}
