package distributed_sota.dronefleet_service.infrastructure.adapter;

import common.hexagonal.Adapter;
import distributed_sota.dronefleet_service.application.port.DeliveryServicePort;
import distributed_sota.dronefleet_service.domain.model.Location;
import distributed_sota.dronefleet_service.domain.model.DroneId;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Adapter
@Component
public class DeliveryAdapter implements DeliveryServicePort {

    private final RestTemplate restTemplate;
    private final String deliveryServiceBaseUrl = "http://localhost:8080/deliveries";

    public DeliveryAdapter() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public boolean deliveryExists(String deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId + "/exists";
        ResponseEntity<Boolean> response = restTemplate.getForEntity(url, Boolean.class);
        return Boolean.TRUE.equals(response.getBody());
    }

    @Override
    public Location getPickupLocation(String deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId + "/pickup";
        ResponseEntity<LocationDTO> response = restTemplate.getForEntity(url, LocationDTO.class);
        if (response.getBody() == null) throw new RuntimeException("Pickup location not found");
        return response.getBody().toLocation();
    }

    @Override
    public Location getDropoffLocation(String deliveryId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId + "/dropoff";
        ResponseEntity<LocationDTO> response = restTemplate.getForEntity(url, LocationDTO.class);
        if (response.getBody() == null) throw new RuntimeException("Dropoff location not found");
        return response.getBody().toLocation();
    }


    @Override
    public void assignDroneToDelivery(String deliveryId, String droneId) {
        String url = deliveryServiceBaseUrl + "/" + deliveryId + "/assignDrone";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        AssignDroneRequest request = new AssignDroneRequest(droneId);
        HttpEntity<AssignDroneRequest> entity = new HttpEntity<>(request, headers);

        restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
    }

    private record LocationDTO(double lat, double lon) {
        public Location toLocation() {
            return new Location(lat, lon);
        }
    }

    private record AssignDroneRequest(String droneId) {}
}
