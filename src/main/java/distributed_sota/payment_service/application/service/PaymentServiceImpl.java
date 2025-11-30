package distributed_sota.payment_service.application.service;

import distributed_sota.payment_service.application.port.*;
import distributed_sota.payment_service.application.exception.*;
import distributed_sota.payment_service.domain.event.*;
import distributed_sota.payment_service.domain.model.*;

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
    public Payment onPaymentRequested(String deliveryId, String userId, Amount amount)
            throws DeliveryNotFoundException, UserNotFoundException {

        logger.log(Level.INFO, "onPaymentRequested: {0} {1} {2}", new Object[]{deliveryId, userId, amount});

        if (!userService.userExists(userId)) {
            throw new UserNotFoundException(userId);
        }
        if (!deliveryService.deliveryExists(deliveryId)) {
            throw new DeliveryNotFoundException(deliveryId);
        }

        PaymentId paymentId = PaymentId.from(userId, deliveryId);
        Payment payment = Payment.create(paymentId, userId, deliveryId, amount);
        repository.save(payment);

        // publish initiated event
        PaymentInitiatedEvent ev = payment.markPaymentInitiated();
        eventPublisher.publishEvent(ev);

        return payment;
    }

    @Override
    public void startPayment(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "startPayment: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        // publish initiated again (optional) and kick external processing
        PaymentInitiatedEvent ev = p.markPaymentInitiated();
        repository.save(p);
        eventPublisher.publishEvent(ev);

        paymentProcess.processPayment(p.getPaymentId(), p.getAmount(), p.getUserId(), p.getDeliveryId());
    }

    @Override
    public void cancelPayment(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "cancelPayment: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        PaymentFailedEvent ev = p.markPaymentFailed("cancelled");
        repository.save(p);
        eventPublisher.publishEvent(ev);
    }

    @Override
    public void onPaymentSuceeded(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onPaymentSucceeded: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        PaymentSucceededEvent ev = p.markPaymentConfirmed();
        repository.save(p);
        eventPublisher.publishEvent(ev);
    }

    @Override
    public void onPaymentFailed(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onPaymentFailed: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        PaymentFailedEvent ev = p.markPaymentFailed("external-failed");
        repository.save(p);
        eventPublisher.publishEvent(ev);
    }

    @Override
    public Payment onRefundRequested(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundRequested: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        RefundIssuedEvent ev = p.markRefundIssued();
        repository.save(p);
        eventPublisher.publishEvent(ev);

        return p;
    }

    @Override
    public void startRefund(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "startRefund: {0}", paymentId);
        // For simplicity we call paymentProcess.processPayment again or implement processRefund
        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        RefundIssuedEvent ev = p.markRefundIssued();
        repository.save(p);
        eventPublisher.publishEvent(ev);

        // In a real world you should call a processRefund; for now we simulate via processPayment semantics:
        paymentProcess.processPayment(p.getPaymentId(), p.getAmount(), p.getUserId(), p.getDeliveryId());
    }

    @Override
    public void onRefundSucceeded(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundSucceeded: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        RefundSucceededEvent ev = p.markRefundSucceeded();
        repository.save(p);
        eventPublisher.publishEvent(ev);
    }

    @Override
    public void onRefundFailed(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "onRefundFailed: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        RefundFailedEvent ev = p.markRefundFailed("external-refund-failed");
        repository.save(p);
        eventPublisher.publishEvent(ev);
    }

    @Override
    public Payment.PaymentState getPaymentState(PaymentId paymentId) throws PaymentNotFoundException {
        logger.log(Level.INFO, "getPaymentState: {0}", paymentId);

        Payment p = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId.toString()));

        return p.getState();
    }
}
