package distributed_sota.payment_service.application;

import common.hexagonal.InBoundPort;
import distributed_sota.payment_service.application.DeliveryNotFoundException;
import distributed_sota.payment_service.domain.*;

import java.util.List;
@InBoundPort
public interface PaymentService {

    /**
     * Create a payment
     * @param deliveryId
     * @param userName
     * @param amount
     * @return
     * @throws DeliveryNotFoundException
     * @throws UserNotFoundException
     */
    Payment onPaymentRequested(DeliveryId deliveryId, UserId userName, Amount amount) throws DeliveryNotFoundException, UserNotFoundException;

    /**
     * Appelle externe pour vraiment faire la payment
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void startPayment(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     * Annule payment avant qu'il est lieu
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void cancelPayment(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     * state -> completed et publish event
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void onPaymentSuceeded(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     *
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void onPaymentFailed(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     *
     * @param paymentId
     * @return
     * @throws PaymentNotFoundException
     */
    Payment onRefundRequested(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     * Appelle externe pour vraiment faire la payment
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void startRefund(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     *
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void onRefundSucceeded(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     *
     * @param paymentId
     * @throws PaymentNotFoundException
     */
    void onRefundFailed(PaymentId paymentId) throws PaymentNotFoundException;

    /**
     *
     * @param paymentId
     * @return
     * @throws PaymentNotFoundException
     */
    Payment.PaymentState getPaymentState(PaymentId paymentId) throws PaymentNotFoundException;

}