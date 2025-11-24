package distributed_sota.payment_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.payment_service.domain.Amount;
import distributed_sota.payment_service.domain.DeliveryId;
import distributed_sota.payment_service.domain.PaymentId;
import distributed_sota.payment_service.domain.UserId;

@OutBoundPort
public interface PaymentProcessPort {


    void processPayment(
            PaymentId paymentId,
            Amount amount,
            UserId userId,
            DeliveryId deliveryId
    );
}
