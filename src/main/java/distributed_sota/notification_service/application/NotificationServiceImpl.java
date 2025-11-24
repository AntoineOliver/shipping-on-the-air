package distributed_sota.notification_service.application;

import distributed_sota.notification_service.domain.*;

public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    public NotificationServiceImpl(NotificationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void notify(Notification notification) {
        repository.save(notification);
    }

    @Override
    public DeliveryStatusView getDeliveryStatus(String deliveryId) {

        NotificationStatus lastStatus = repository.findLastStatusByDeliveryId(deliveryId);

        if (lastStatus == null) {
            return new DeliveryStatusView(
                    deliveryId,
                    "UNKNOWN",
                    null,
                    null
            );
        }

        return new DeliveryStatusView(
                lastStatus.deliveryId(),
                lastStatus.status(),
                lastStatus.updatedAt(),
                lastStatus.droneLocation()
        );
    }
}
