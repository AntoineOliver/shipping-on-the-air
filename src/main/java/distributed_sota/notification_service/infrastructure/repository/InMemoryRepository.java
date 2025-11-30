package distributed_sota.notification_service.infrastructure;

import distributed_sota.notification_service.application.NotificationRepository;
import distributed_sota.notification_service.domain.Notification;
import distributed_sota.notification_service.domain.NotificationStatus;

import java.util.ArrayList;
import java.util.List;

public class InMemoryRepository implements NotificationRepository {

    private final List<Notification> store = new ArrayList<>();

    @Override
    public void save(Notification notification) {
        store.add(notification);
    }

    @Override
    public NotificationStatus findLastStatusByDeliveryId(String deliveryId) {
        if (deliveryId == null || deliveryId.isBlank()) return null;

        for (int i = store.size() - 1; i >= 0; i--) {
            Notification n = store.get(i);

            if (deliveryId.equals(n.type())) {

                String status = (n.message() != null) ? n.message().name() : "UNKNOWN";
                return new NotificationStatus(
                        deliveryId,
                        status,
                        n.createdAt(),
                        null
                );
            }
        }
        return null;
    }
    @Override
    public List<Notification> findAll() {
        return new ArrayList<>(store);
    }
}
