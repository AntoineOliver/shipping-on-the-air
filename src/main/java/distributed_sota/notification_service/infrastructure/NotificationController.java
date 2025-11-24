package distributed_sota.notification_service.infrastructure;

import distributed_sota.notification_service.application.NotificationService;
import distributed_sota.notification_service.application.NotificationRepository;
import distributed_sota.notification_service.domain.Notification;
import distributed_sota.notification_service.domain.DeliveryStatusView;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService service;
    private final NotificationRepository repository;

    public NotificationController(NotificationService service, NotificationRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    // ----------------------------------------------------------------------
    // POST /notifications : User or other MS sends a notification (DTO)
    // ----------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody Notification request) {
        try {
            service.notify(request);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ex.getMessage(),
                    ex
            );
        }
    }

    // ----------------------------------------------------------------------
    // GET /notifications : Return all notifications as DTOs
    // ----------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<Notification>> getAll() {
        try {
            return ResponseEntity.ok(service.getAllNotifications());
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ex.getMessage(),
                    ex
            );
        }
    }

    // ----------------------------------------------------------------------
    // GET /notifications/delivery/{deliveryId}
    // Return delivery-related notifications for a given delivery
    // ----------------------------------------------------------------------
    @GetMapping("/delivery/{deliveryId}")
    public ResponseEntity<DeliveryStatusView> getDeliveryStatus(@PathVariable String deliveryId) {
        try {
            DeliveryStatusView view = service.getDeliveryStatus(deliveryId);

            if (view == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(view);

        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid deliveryId",
                    ex
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ex.getMessage(),
                    ex
            );
        }
    }
}
