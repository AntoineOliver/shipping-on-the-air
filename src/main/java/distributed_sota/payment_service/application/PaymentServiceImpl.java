package distributed_sota.payment_service.application;

import distributed_sota.payment_service.domain.*;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = Logger.getLogger(PaymentServiceImpl.class.getName());

    private final PaymentRepository repository;
    private final EventPublisherPort eventPublisher;
    private final UserServicePort userService;
    private final DeliveryServicePort deliveryService;
    private final PaymentProcessPort paymentProcess;

    public PaymentServiceImpl(
            PaymentRepository repository,
            EventPublisherPort eventPublisher,
            UserServicePort userService,
            DeliveryServicePort deliveryService,
            PaymentProcessPort paymentProcess
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.userService = userService;
        this.deliveryService = deliveryService;
        this.paymentProcess = paymentProcess;
    }


    @Override
    public Payment onPaymentRequested(DeliveryId deliveryId, UserId userId, Amount amount)
            throws DeliveryNotFoundException, UserNotFoundException {

        logger.log(Level.INFO, "onPaymentRequested: {0} {1} {2}",
                new Object[]{deliveryId, userId, amount});

        if (!userService.userExists(userId)) {
            throw new UserNotFoundException(userId.value());
        }

        if (!deliveryService.deliveryExists(deliveryId)) {
            throw new DeliveryNotFoundException(deliveryId.id());
        }

        PaymentId paymentId = PaymentId.from(userId, deliveryId);
        Payment payment = Payment.create(paymentId, userId, deliveryId, amount);

        repository.save(payment);
        eventPublisher.publishEvent(payment.markPaymentInitiated());

        return payment;
    }


    @Override
    public void startPayment(PaymentId paymentId) throws PaymentNotFoundException {

        logger.log(Level.INFO, "startPayment: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        PaymentInitiatedEvent event = p.markPaymentInitiated();

        repository.save(p);
        eventPublisher.publishEvent(event);

        paymentProcess.processPayment(p.getPaymentId(), p.getAmount(), p.getUserId(), p.getDeliveryId());
    }


    @Override
    public void cancelPayment(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "cancelPayment: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        PaymentFailedEvent event = p.markPaymentFailed();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public void onPaymentSuceeded(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onPaymentSucceeded: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        PaymentSucceededEvent event = p.markPaymentConfirmed();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public void onPaymentFailed(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onPaymentFailed: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        PaymentFailedEvent event = p.markPaymentFailed();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public Payment onRefundRequested(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundRequested: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        RefundIssuedEvent event = p.markRefundIssued();

        repository.save(p);
        eventPublisher.publishEvent(event);

        return p;
    }


    @Override
    public void startRefund(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "startRefund: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        RefundIssuedEvent event = p.markRefundIssued();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public void onRefundSucceeded(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundSucceeded: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        RefundSucceededEvent event = p.markRefundSucceeded();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public void onRefundFailed(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundFailed: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        RefundFailedEvent event = p.markRefundFailed();

        repository.save(p);
        eventPublisher.publishEvent(event);
    }


    @Override
    public Payment.PaymentState getPaymentState(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "getPaymentState: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.id()));

        return p.getState();
    }
}
