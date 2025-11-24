package distributed_sota.payment_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.payment_service.domain.PaymentEvent;

@OutBoundPort
public interface EventPublisherPort {

    void publishEvent(PaymentEvent event);
}
