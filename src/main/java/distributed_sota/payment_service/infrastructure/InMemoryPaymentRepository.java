package distributed_sota.payment_service.infrastructure;

import common.hexagonal.Adapter;
import distributed_sota.payment_service.application.PaymentRepository;
import distributed_sota.payment_service.domain.Payment;
import distributed_sota.payment_service.domain.PaymentId;

import java.util.HashMap;
import java.util.Optional;

@Adapter
public class InMemoryPaymentRepository implements PaymentRepository {

    private final HashMap<String, Payment> storage = new HashMap<>();

    @Override
    public void save(Payment payment) {
        storage.put(payment.getPaymentId().id(), payment);
    }

    @Override
    public Optional<Payment> findById(PaymentId paymentId) {
        return Optional.ofNullable(storage.get(paymentId.id()));
    }

    @Override
    public void delete(PaymentId paymentId) {
        storage.remove(paymentId.id());
    }

    @Override
    public boolean isPresent(PaymentId paymentId) {
        return storage.containsKey(paymentId.id());
    }
}
