package distributed_sota.delivery_service.infrastructure.adapter;

import distributed_sota.delivery_service.application.exception.DroneAssignmentFailedException;
import distributed_sota.delivery_service.application.dto.DroneAssignmentRequestDTO;
import distributed_sota.delivery_service.application.dto.DroneAssignmentResponseDTO;
import distributed_sota.delivery_service.application.port.DroneFleetPort;
import distributed_sota.delivery_service.domain.model.Delivery;
import distributed_sota.delivery_service.domain.model.DeliveryId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DroneFleetAdapter implements DroneFleetPort {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public DroneFleetAdapter(@Value("${dronefleet.url:http://localhost:8081/drones}") String baseUrl) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
    }

    @Override
    public String requestDrone(Delivery delivery) throws DroneAssignmentFailedException {

        String url = baseUrl + "/assign";

        DroneAssignmentRequestDTO body = new DroneAssignmentRequestDTO(
                delivery.getId().id(),
                delivery.getRequest().pickupLocation().latitude(),
                delivery.getRequest().pickupLocation().longitude(),
                delivery.getRequest().dropoffLocation().latitude(),
                delivery.getRequest().dropoffLocation().longitude(),
                delivery.getRequest().weight().value(),
                delivery.getRequest().userId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DroneAssignmentRequestDTO> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<DroneAssignmentResponseDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    DroneAssignmentResponseDTO.class
            );

            if (response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null
                    && response.getBody().droneId() != null) {
                return response.getBody().droneId();
            }

        } catch (Exception ignored) {}

        throw new DroneAssignmentFailedException(delivery.getId());
    }
}
