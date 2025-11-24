package distributed_sota.payment_service.application;

import common.ddd.Repository;
import common.hexagonal.OutBoundPort;
import distributed_sota.payment_service.domain.Payment;
import distributed_sota.payment_service.domain.PaymentId;

import java.util.Optional;
@OutBoundPort
public interface PaymentRepository extends Repository {

    void save(Payment payment);

    Optional<Payment> findById(PaymentId paymentId);

    void delete(PaymentId paymentId);

    boolean isPresent(PaymentId paymentId);
}
