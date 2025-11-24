package distributed_sota.delivery_service.infrastructure;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import distributed_sota.delivery_service.application.DeliveryRepository;
import distributed_sota.delivery_service.application.DeliveryService;
import distributed_sota.delivery_service.domain.Delivery;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.DeliveryRequest;
import distributed_sota.delivery_service.application.InvalidDeliveryRequestException;
import distributed_sota.delivery_service.application.PaymentFailedException;
import distributed_sota.delivery_service.application.DeliveryNotFoundException;
import distributed_sota.delivery_service.application.DeliveryAlreadyCompletedException;
import distributed_sota.delivery_service.application.DeliveryAlreadyStartedException;
import distributed_sota.delivery_service.application.RefundFailedException;

import java.util.Optional;

@RestController
@RequestMapping("/deliveries")
public class DeliveryController {

    private final DeliveryService service;
    private final DeliveryRepository repository;

    public DeliveryController(DeliveryService service, DeliveryRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    /**
     * POST /deliveries
     */
    @PostMapping
    public ResponseEntity<Delivery> create(@RequestBody DeliveryRequest request) {
        try {
            Delivery created = service.createDelivery(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (InvalidDeliveryRequestException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    /**
     * POST /deliveries/{id}/start
     *
     * Note: DeliveryService.requestDeliveryStart expects a Delivery object,
     * donc on le récupère depuis le dépôt avant d'appeler la méthode.
     */
    @PostMapping("/{id}/start")
    public ResponseEntity<Delivery> start(@PathVariable String id) {
        DeliveryId deliveryId = new DeliveryId(id);
        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery not found: " + id));
        try {
            Delivery started = service.requestDeliveryStart(d);
            return ResponseEntity.ok(started);
        } catch (InvalidDeliveryRequestException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (PaymentFailedException ex) {
            // payment failed while starting
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    /**
     * GET /deliveries/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Delivery> get(@PathVariable String id) {
        DeliveryId deliveryId = new DeliveryId(id);
        Optional<Delivery> opt = repository.findById(deliveryId);
        return opt.map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery not found: " + id));
    }

    /**
     * POST /deliveries/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable String id) {
        DeliveryId deliveryId = new DeliveryId(id);
        try {
            service.cancelDelivery(deliveryId);
            return ResponseEntity.noContent().build();
        } catch (DeliveryNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (DeliveryAlreadyCompletedException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        } catch (RefundFailedException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Refund failed: " + ex.getMessage(), ex);
        } catch (DeliveryAlreadyStartedException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }
}
