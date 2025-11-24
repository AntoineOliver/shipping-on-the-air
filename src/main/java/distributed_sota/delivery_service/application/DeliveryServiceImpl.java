package distributed_sota.delivery_service.application;

import distributed_sota.delivery_service.domain.*;

import java.util.logging.Level;
import java.util.logging.Logger;

public class DeliveryServiceImpl implements DeliveryService {

    private static final Logger logger = Logger.getLogger(DeliveryServiceImpl.class.getName());

    private final DeliveryRepository repository;
    private final EventPublisherPort eventPublisher;
    private final PaymentPort paymentPort;
    private final DroneFleetPort droneFleetPort;
    private final DeliveryCalculator calculator;

    public DeliveryServiceImpl(
            DeliveryRepository repository,
            EventPublisherPort eventPublisher,
            PaymentPort paymentPort,
            DroneFleetPort droneFleetPort,
            DeliveryCalculator calculator
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.paymentPort = paymentPort;
        this.droneFleetPort = droneFleetPort;
        this.calculator = calculator;
    }

    @Override
    public Delivery createDelivery(DeliveryRequest request) throws InvalidDeliveryRequestException {
        logger.log(Level.INFO, "create delivery: " + request.userId());
        validateRequest(request);

        Distance distance = calculator.computeDistance(request.pickup(), request.dropoff());
        ETA eta = calculator.computeETA(distance);
        Price price = calculator.computePrice(distance, request.weight());

        if (!calculator.isFeasible(eta, request.timeStart(), request.timeEnd()))
            throw new InvalidDeliveryRequestException("Delivery request's time is invalid");

        DeliveryId id = new DeliveryId("4"); // TODO: inject generator
        Delivery d = new Delivery(id, request, eta, price);
        repository.addDelivery(d);
        eventPublisher.publish(new DeliveryCreatedEvent(id));

        return d;
    }

    private void validateRequest(DeliveryRequest request) throws InvalidDeliveryRequestException {
        try {
            if (request.pickup().equals(request.dropoff()))
                throw new IllegalArgumentException("pickup and dropoff cannot be the same");
        } catch (IllegalArgumentException ex) {
            throw new InvalidDeliveryRequestException(ex.getMessage());
        }
    }

    @Override
    public Delivery requestDeliveryStart(Delivery delivery)
            throws InvalidDeliveryRequestException, PaymentFailedException {

        logger.log(Level.INFO,
                "request delivery start: " + delivery.getId() + " " + delivery.getRequest().userId());

        delivery.markPaymentPending();
        repository.saveDelivery(delivery);

        eventPublisher.publish(new DeliveryRequestedEvent(delivery.getId()));
        paymentPort.requestPayment(delivery.getId(), delivery.getPrice());

        logger.log(Level.INFO, "Delivery {0} requested, payment started", delivery.getId());
        return delivery;
    }

    @Override
    public void onPaymentAccepted(DeliveryId deliveryId) throws DeliveryNotFoundException, DroneAssignmentFailedException {

        logger.log(Level.INFO, "request Drone assignment: {0}", deliveryId);

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DroneRequestedEvent event = d.requestDrone();

        repository.updateDelivery(d);
        eventPublisher.publish(event);
        droneFleetPort.requestDrone(deliveryId);

        logger.log(Level.INFO, "Drone assignment requested for delivery {0}", deliveryId);
    }


    @Override
    public void onDroneAssigned(DeliveryId deliveryId, DroneId droneId)
            throws DeliveryNotFoundException {

        logger.log(Level.INFO, "Drone Assigned : {0}", deliveryId);

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        d.assignDrone(droneId);
        repository.updateDelivery(d);
    }

    @Override
    public void onDroneAtPickup(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DeliveryStarted event = d.markPickedUp();
        repository.updateDelivery(d);

        eventPublisher.publish(event);
    }

    @Override
    public void onDroneLocationUpdated(DeliveryId deliveryId, DroneId droneId, double latitude, double longitude)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        d.updateDroneLocation(new Location(latitude, longitude));

        ETA newEta = calculator.updateETA(
                d.getDroneLocation().orElse(d.getRequest().pickup()),
                d.getRequest().dropoff()
        );

        d.updateETA(newEta);
        repository.updateDelivery(d);

        EtaUpdatedEvent event = EtaUpdatedEvent.from(deliveryId, droneId, newEta, d.getRemainingDuration());
        eventPublisher.publish(event);
    }




    @Override
    public void onDroneDelivered(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DeliveryCompletedEvent event = d.markDelivered();
        repository.updateDelivery(d);

        eventPublisher.publish(event);
    }

    @Override
    public void onDroneReturningToBase(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        if (!d.isCompleted()) {
            DeliveryCompletedEvent event = d.complete();
            repository.updateDelivery(d);
            eventPublisher.publish(event);
        }
    }

    @Override
    public void cancelDelivery(DeliveryId deliveryId)
            throws DeliveryNotFoundException, DeliveryAlreadyCompletedException,
            RefundFailedException, DeliveryAlreadyStartedException {

        logger.log(Level.INFO, "cancel delivery : " + deliveryId);

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DeliveryCanceledEvent event = d.cancel();
        repository.updateDelivery(d);

        eventPublisher.publish(event);

        if (event.refundNeeded()) {
            logger.log(Level.INFO, "Refund required for delivery {0}", deliveryId);
            paymentPort.requestRefund(deliveryId, d.getPrice());
        }

        logger.log(Level.INFO, "Delivery {0} cancelled", deliveryId);
    }

    @Override
    public DeliveryStatus getDeliveryStatus(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        return d.getStatus();
    }

    @Override
    public RemainingDuration getTimeLeft(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        return d.getRemainingDuration();
    }

    @Override
    public void completeDelivery(DeliveryId deliveryId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DeliveryCompletedEvent event = d.complete();
        repository.updateDelivery(d);

        eventPublisher.publish(event);
    }

    public void failDelivery(DeliveryId deliveryId, String reason) throws DeliveryNotFoundException, RefundFailedException {
        Delivery d = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));

        DeliveryFailedEvent event = d.markFailed(reason);
        repository.updateDelivery(d);
        eventPublisher.publish(event);

        // Optionnel : déclencher un remboursement si nécessaire
        if (d.getStatus() == DeliveryStatus.PAYMENT_CONFIRMED ||
                d.getStatus() == DeliveryStatus.DRONE_ASSIGNMENT_REQUESTED) {
            paymentPort.requestRefund(deliveryId, d.getPrice());
        }
    }

}
