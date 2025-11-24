package distributed_sota.dronefleet_service.infrastructure;

import distributed_sota.dronefleet_service.application.DroneService;
import distributed_sota.dronefleet_service.domain.DroneId;
import distributed_sota.delivery_service.domain.DeliveryId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/drones")
public class DroneFleetControler {

    private final DroneService droneService;

    public DroneFleetControler(DroneService droneService) {
        this.droneService = droneService;
    }

    @PostMapping("/assign")
    public ResponseEntity<DroneAssignmentResponse> assignDrone(@RequestBody DroneAssignmentRequest request) {
        DeliveryId deliveryId = new DeliveryId(request.deliveryId());

        try {
            droneService.onDroneRequested(deliveryId);

            // Après appel, on récupère le drone assigné
            DroneId assignedDroneId = droneService
                    .getAssignedDroneId(deliveryId) // il faudra ajouter cette méthode dans DroneService
                    .orElseThrow(() -> new RuntimeException("Drone was not assigned"));

            return ResponseEntity.ok(new DroneAssignmentResponse(assignedDroneId.id()));

        } catch (Exception e) {
            return ResponseEntity.status(400).body(new DroneAssignmentResponse(null, e.getMessage()));
        }
    }

    // DTO
    public record DroneAssignmentRequest(String deliveryId) { }

    public record DroneAssignmentResponse(String droneId, String errorMessage) {
        public DroneAssignmentResponse(String droneId) {
            this(droneId, null);
        }
    }
}
