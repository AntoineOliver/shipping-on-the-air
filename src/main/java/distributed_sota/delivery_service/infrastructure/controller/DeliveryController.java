package distributed_sota.delivery_service.infrastructure.controller;

import distributed_sota.delivery_service.application.exception.DeliveryNotFoundException;
import distributed_sota.delivery_service.application.port.DeliveryService;
import distributed_sota.delivery_service.application.dto.*;
import distributed_sota.delivery_service.domain.model.*;
import distributed_sota.delivery_service.infrastructure.mapper.DeliveryMapper;
import distributed_sota.delivery_service.domain.model.Delivery;
import distributed_sota.delivery_service.domain.model.DeliveryId;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping
    public ResponseEntity<String> createDelivery(@RequestBody DeliveryRequestDTO dto) throws Exception {
        Delivery delivery = deliveryService.createDelivery(dto);
        return ResponseEntity.ok(delivery.getId().id());
    }

    @PostMapping("/{deliveryId}/start")
    public ResponseEntity<Void> start(@PathVariable String deliveryId) throws Exception {
        deliveryService.requestDeliveryStart(DeliveryId.of(deliveryId));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{deliveryId}/status")
    public ResponseEntity<DeliveryStatusDTO> getStatus(@PathVariable String deliveryId) throws DeliveryNotFoundException {
        DeliveryStatus status = deliveryService.getDeliveryStatus(DeliveryId.of(deliveryId));
        return ResponseEntity.ok(new DeliveryStatusDTO(deliveryId,status.name()));
    }

    @GetMapping("/{deliveryId}/remaining-time")
    public ResponseEntity<RemainingDurationDTO> remaining(@PathVariable String deliveryId) throws DeliveryNotFoundException {
        RemainingDuration remaining = deliveryService.getTimeLeft(DeliveryId.of(deliveryId));
        return ResponseEntity.ok(new RemainingDurationDTO(deliveryId,remaining.value().toMinutes()));
    }

}
