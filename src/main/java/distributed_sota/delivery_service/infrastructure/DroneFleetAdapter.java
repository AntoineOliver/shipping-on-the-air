package distributed_sota.delivery_service.infrastructure;

import distributed_sota.delivery_service.application.DroneAssignmentFailedException;
import distributed_sota.delivery_service.application.DroneFleetPort;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.DroneId;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DroneFleetAdapter implements DroneFleetPort {

    private final RestTemplate restTemplate;
    private final String droneFleetBaseUrl = "http://localhost:8081/drones";

    public DroneFleetAdapter() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public DroneId requestDrone(DeliveryId deliveryId) throws DroneAssignmentFailedException {

        String url = droneFleetBaseUrl + "/assign";

        DroneAssignmentRequest requestBody =
                new DroneAssignmentRequest(deliveryId.id());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<DroneAssignmentRequest> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<DroneAssignmentResponse> response =
                restTemplate.exchange(url, HttpMethod.POST, entity, DroneAssignmentResponse.class);

        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().droneId() == null) {

            throw new DroneAssignmentFailedException(deliveryId);
        }

        return new DroneId(response.getBody().droneId());
    }

    public record DroneAssignmentRequest(String deliveryId) { }

    public record DroneAssignmentResponse(String droneId) { }

}
