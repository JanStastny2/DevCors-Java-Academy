package devcors.com.GpsApplication.service;

import devcors.com.GpsApplication.config.RabbitConfig;
import devcors.com.GpsApplication.data.CarLocation;
import devcors.com.GpsApplication.data.repository.CarLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
@Slf4j
public class CarLocationConsumer {

    private final CarLocationRepository carLocationRepository;
    private final WebClient webClient;

    @RabbitListener(queues = RabbitConfig.QUEUE_NAME)
    public void receiveMessage(CarLocation carLocation) {
        Boolean carExists = webClient
                .get()
                .uri("/api/cars/{carId}", carLocation.getCarId())
                .retrieve()
                .toBodilessEntity()
                .map(response -> true)
                .onErrorReturn(false)
                .block();

        if (Boolean.TRUE.equals(carExists)) {
            carLocation.setId(null);
            carLocationRepository.save(carLocation);
            log.info("Car location saved for ID: {}", carLocation.getCarId());
        } else {
            log.warn("Car with id {} does not exist (received 4xx/5xx response), ignoring location.", carLocation.getCarId());
        }
    }
}
