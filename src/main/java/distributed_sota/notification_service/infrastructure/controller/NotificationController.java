package distributed_sota.notification_service.infrastructure.controller;

import distributed_sota.notification_service.application.NotificationService;
import distributed_sota.notification_service.application.*;
import distributed_sota.notification_service.domain.Notification;
import distributed_sota.notification_service.domain.NotificationType;
import distributed_sota.notification_service.domain.UserId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    // ----------------------------------------------------------------------
    // POST /notifications : send a notification (DTO)
    // ----------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody NotificationRequestDTO request) {
        try {
            Notification domain = new Notification(
                    new UserId(request.userId()),
                    NotificationType.valueOf(request.type()),
                    request.message(),
                    request.createdAt()
            );

            service.notify(domain);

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
    // GET /notifications : return all notifications as DTO
    // ----------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<NotificationResponseDTO>> getAll() {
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
    // ----------------------------------------------------------------------
    @GetMapping("/delivery/{deliveryId}")
    public ResponseEntity<DeliveryStatusViewDTO> getDeliveryStatus(@PathVariable String deliveryId) {
        try {
            DeliveryStatusViewDTO view = service.getDeliveryStatus(deliveryId);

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
