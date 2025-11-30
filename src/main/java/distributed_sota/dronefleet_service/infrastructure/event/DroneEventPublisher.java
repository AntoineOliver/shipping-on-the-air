package distributed_sota.dronefleet_service.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import distributed_sota.dronefleet_service.application.port.EventPublisherPort;
import distributed_sota.dronefleet_service.domain.event.DroneEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DroneEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();

    public DroneEventPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @Override
    public void publish(DroneEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            kafka.send("drone-events", json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish drone event", e);
        }
    }
}
