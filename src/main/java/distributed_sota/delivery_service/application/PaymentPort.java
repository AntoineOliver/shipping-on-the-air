package distributed_sota.delivery_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.Price;

@OutBoundPort
public interface PaymentPort {

    void requestPayment(DeliveryId deliveryId, Price amount) throws PaymentFailedException;

    void requestRefund(DeliveryId deliveryId, Price amount) throws RefundFailedException;
}
