package distributed_sota.dronefleet_service.infrastructure.controller;

import distributed_sota.dronefleet_service.application.dto.*;
import distributed_sota.dronefleet_service.application.port.DroneService;
import distributed_sota.dronefleet_service.domain.model.DroneId;
import distributed_sota.dronefleet_service.domain.model.Location;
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
    public ResponseEntity<DroneAssignmentResponseDTO> assignDrone(
            @RequestBody DroneAssignmentRequestDTO request) {
        try {

            droneService.onDroneRequested(request.deliveryId(),new Location(request.pickupLat(), request.pickupLng()),new Location(request.dropoffLat(), request.dropoffLng()));
            DroneId assignedDroneId = droneService.getAssignedDroneId(request.deliveryId())
                    .orElseThrow(() -> new RuntimeException("Drone was not assigned"));

            return ResponseEntity.ok(new DroneAssignmentResponseDTO(assignedDroneId.id()));

        } catch (Exception e) {
            return ResponseEntity.status(400).body(new DroneAssignmentResponseDTO(null, e.getMessage()));
        }
    }

}
