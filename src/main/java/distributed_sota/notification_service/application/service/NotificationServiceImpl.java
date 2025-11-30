package distributed_sota.notification_service.application;

import distributed_sota.notification_service.domain.*;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    public NotificationServiceImpl(NotificationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void notify(Notification notification) {

        NotificationRequestDTO notifRequest = new NotificationRequestDTO(
                notification.userId().toString(),
                notification.message().name(),
                notification.type(),
                Instant.now()
        );

        repository.save(notification);
    }

    @Override
    public DeliveryStatusViewDTO getDeliveryStatus(String deliveryId) {

        NotificationStatus lastStatus = repository.findLastStatusByDeliveryId(deliveryId);

        if (lastStatus == null) {
            return new DeliveryStatusViewDTO(
                    deliveryId,
                    "UNKNOWN",
                    null,
                    null
            );
        }

        return new DeliveryStatusViewDTO(
                lastStatus.deliveryId(),
                lastStatus.status(),
                lastStatus.updatedAt(),
                lastStatus.droneLocation()
        );
    }

    @Override
    public List<NotificationResponseDTO> getAllNotifications() {
        List<Notification> notifications = repository.findAll();

        return notifications.stream()
                .map(notification -> new NotificationResponseDTO(
                        notification.userId().value(),
                        notification.message().name(),
                        notification.type(),
                        notification.createdAt()
                ))
                .collect(Collectors.toList());
    }
}
