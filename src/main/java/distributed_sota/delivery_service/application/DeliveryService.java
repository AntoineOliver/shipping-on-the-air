package distributed_sota.delivery_service.application;

import common.hexagonal.InBoundPort;
import distributed_sota.delivery_service.domain.*;
import distributed_sota.delivery_service.infrastructure.DroneEvent;

import java.util.List;

@InBoundPort
public interface DeliveryService {

    /**
     *
     * @param request
     * @return
     * @throws InvalidDeliveryRequestException
     */
    Delivery createDelivery(DeliveryRequest request) throws InvalidDeliveryRequestException;

    /**
     *
     * @param delivery
     * @return
     * @throws InvalidDeliveryRequestException
     */
    Delivery requestDeliveryStart(Delivery delivery) throws InvalidDeliveryRequestException, PaymentFailedException;

    /**
     *
     * @param deliveryId
     * @throws DeliveryNotFoundException
     */
    void onPaymentAccepted(DeliveryId deliveryId) throws DeliveryNotFoundException, DroneAssignmentFailedException;

    void onDroneAssigned(DeliveryId deliveryId, DroneId droneId)
            throws DeliveryNotFoundException;

    /**
     *
     * @param deliveryId
     * @throws DeliveryNotFoundException
     * @throws DeliveryAlreadyCompletedException
     */
    void cancelDelivery(DeliveryId deliveryId) throws DeliveryNotFoundException, DeliveryAlreadyCompletedException, RefundFailedException, DeliveryAlreadyStartedException;

    void failDelivery(DeliveryId deliveryId, String reason) throws DeliveryNotFoundException, DeliveryAlreadyCompletedException, RefundFailedException;

    void onDroneAtPickup(DeliveryId deliveryId) throws DeliveryNotFoundException;

    void onDroneLocationUpdated(DeliveryId deliveryId, DroneId droneId, double latitude, double longitude) throws DeliveryNotFoundException;

    void onDroneDelivered(DeliveryId deliveryId) throws DeliveryNotFoundException;

    void onDroneReturningToBase(DeliveryId deliveryId) throws DeliveryNotFoundException;

    DeliveryStatus getDeliveryStatus(DeliveryId deliveryId) throws DeliveryNotFoundException;

    RemainingDuration getTimeLeft(DeliveryId deliveryId) throws DeliveryNotFoundException;

    void completeDelivery(DeliveryId deliveryId) throws DeliveryNotFoundException;
}
