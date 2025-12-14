package devcors.com.GpsApplication.service;

import devcors.com.GpsApplication.config.RabbitConfig;
import devcors.com.GpsApplication.data.CarLocation;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class CarLocationProducer {

    private final RabbitTemplate rabbitTemplate;

    public CarLocationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendLocation(CarLocation location) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_NAME,
                RabbitConfig.ROUTING_KEY,
                location
        );
    }

}


