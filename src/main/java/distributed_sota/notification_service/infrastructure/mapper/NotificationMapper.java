package distributed_sota.notification_service.infrastructure;


import distributed_sota.notification_service.application.DeliveryStatusViewDTO;
import distributed_sota.notification_service.application.NotificationResponseDTO;
import distributed_sota.notification_service.domain.DeliveryStatusView;
import distributed_sota.notification_service.domain.Notification;

public class NotificationMapper {

    public static NotificationResponseDTO toDTO(Notification domain) {
        return new NotificationResponseDTO(
                domain.userId().value(),
                domain.message().name(),
                domain.type(),
                domain.createdAt()
        );
    }

    public static DeliveryStatusViewDTO toDTO(DeliveryStatusView domain) {
        return new DeliveryStatusViewDTO(
                domain.deliveryId().toString(),
                domain.status(),
                domain.updatedAt(),
                domain.droneLocation()
        );
    }
}
