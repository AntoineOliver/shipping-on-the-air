package distributed_sota.dronefleet_service.infrastructure;

import distributed_sota.dronefleet_service.application.DeliveryServicePort;
import distributed_sota.dronefleet_service.domain.Location;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.dronefleet_service.domain.DroneId;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DeliveryAdapter implements DeliveryServicePort {

    private final RestTemplate restTemplate;
    private final String deliveryServiceBaseUrl = "http://localhost:8080/deliveries";

    public DeliveryAdapter() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public boolean deliveryExists(DeliveryId deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId.id() + "/exists";
        ResponseEntity<Boolean> response = restTemplate.getForEntity(url, Boolean.class);
        return Boolean.TRUE.equals(response.getBody());
    }

    @Override
    public Location getPickupLocation(DeliveryId deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId.id() + "/pickup";
        ResponseEntity<LocationDTO> response = restTemplate.getForEntity(url, LocationDTO.class);
        if (response.getBody() == null) throw new RuntimeException("Pickup location not found");
        return response.getBody().toLocation();
    }

    @Override
    public Location getDropoffLocation(DeliveryId deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId.id() + "/dropoff";
        ResponseEntity<LocationDTO> response = restTemplate.getForEntity(url, LocationDTO.class);
        if (response.getBody() == null) throw new RuntimeException("Dropoff location not found");
        return response.getBody().toLocation();
    }

    @Override
    public void assignDroneToDelivery(DeliveryId deliveryId, DroneId droneId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId.id() + "/assignDrone";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        AssignDroneRequest request = new AssignDroneRequest(droneId.id());
        HttpEntity<AssignDroneRequest> entity = new HttpEntity<>(request, headers);

        restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
    }

    // DTOs internes
    private record LocationDTO(double lat, double lon) {
        public Location toLocation() {
            return new Location(lat, lon);
        }
    }

    private record AssignDroneRequest(String droneId) {}
}
