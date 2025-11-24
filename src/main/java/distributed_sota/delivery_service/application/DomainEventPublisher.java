package distributed_sota.delivery_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.DeliveryEvent;


@OutBoundPort
public interface DomainEventPublisher {
    void publishEvent(DeliveryEvent event);
}
