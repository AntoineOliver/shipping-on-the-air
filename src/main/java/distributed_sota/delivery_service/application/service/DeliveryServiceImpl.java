package distributed_sota.delivery_service.application.service;

import distributed_sota.delivery_service.application.dto.DeliveryRequestDTO;
import distributed_sota.delivery_service.application.exception.*;
import distributed_sota.delivery_service.application.port.*;
import distributed_sota.delivery_service.domain.event.*;
import distributed_sota.delivery_service.domain.model.*;
import distributed_sota.delivery_service.domain.service.DeliveryCalculator;

import distributed_sota.delivery_service.infrastructure.mapper.DeliveryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository repository;
    private final DeliveryCalculator calculator;
    private final PaymentPort paymentPort;
    private final DroneFleetPort droneFleetPort;
    private final DomainEventPublisher domainEventPublisher;

    public DeliveryServiceImpl(
            DeliveryRepository repository,
            DeliveryCalculator calculator,
            PaymentPort paymentPort,
            DroneFleetPort droneFleetPort, DomainEventPublisher domainEventPublisher
    ) {
        this.repository = repository;
        this.calculator = calculator;
        this.paymentPort = paymentPort;
        this.droneFleetPort = droneFleetPort;
        this.domainEventPublisher = domainEventPublisher;
    }

    // -------------------------------------------------------------------------
    // CREATE DELIVERY
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public Delivery createDelivery(DeliveryRequestDTO dto) throws InvalidDeliveryRequestException {


        Delivery d = DeliveryMapper.toDomain(DeliveryId.of(repository.nextId()), dto);

        Distance distance = calculator.computeDistance(d.getRequest().pickupLocation(), d.getRequest().dropoffLocation());
        Price price = calculator.computePrice(distance, d.getRequest().weight());
        ETA eta = calculator.computeETA(distance);

        Delivery delivery = new  Delivery(d.getId(),d.getRequest(),eta,price);
        repository.saveDelivery(delivery);

        return delivery;
    }

    // -------------------------------------------------------------------------
    // REQUEST PAYMENT
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public Delivery requestDeliveryStart(DeliveryId deliveryId) throws PaymentFailedException, DeliveryNotFoundException {

        Delivery delivery = repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));;

        delivery.markPaymentPending();
        repository.updateDelivery(delivery);

        paymentPort.requestPayment(
                delivery.getRequest().userId(),
                delivery.getId(),
                delivery.getPrice()
        );

        return delivery;
    }

    // -------------------------------------------------------------------------
    // PAYMENT ACCEPTED
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public void onPaymentAccepted(DeliveryId id)
            throws DeliveryNotFoundException, DroneAssignmentFailedException {

        Delivery d = repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));

        d.markPaymentConfirmed();
        repository.updateDelivery(d);

        String droneId = droneFleetPort.requestDrone(d);

        d.assignDrone(droneId);
        repository.updateDelivery(d);
    }

    // -------------------------------------------------------------------------
    // DRONE ASSIGNED
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public void onDroneAssigned(DeliveryId id, String droneId)
            throws DeliveryNotFoundException {

        Delivery d = repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));

        d.assignDrone(droneId);
        repository.updateDelivery(d);
    }

    // -------------------------------------------------------------------------
    // CANCEL DELIVERY
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public void cancelDelivery(DeliveryId id)
            throws DeliveryNotFoundException,
            DeliveryAlreadyCompletedException,
            DeliveryAlreadyStartedException,
            RefundFailedException {

        Delivery d = repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));

        DeliveryCanceledEvent event = d.cancel();

        repository.updateDelivery(d);

        if (event.refundNeeded()) {
            paymentPort.requestRefund(d.getRequest().userId(), id, d.getPrice());
        }

        domainEventPublisher.publishEvent(event);
    }


    // -------------------------------------------------------------------------
    // FAILURE
    // -------------------------------------------------------------------------
    @Override
    @Transactional
    public void failDelivery(DeliveryId id, String reason)
            throws DeliveryNotFoundException, DeliveryAlreadyCompletedException, RefundFailedException {

        Delivery d = repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));

        DeliveryFailedEvent event = d.markFailed(reason);

        repository.updateDelivery(d);

        paymentPort.requestRefund(d.getRequest().userId(), id, d.getPrice());

        domainEventPublisher.publishEvent(event);
    }


    @Transactional
    @Override
    public void onDroneAtPickup(DeliveryId deliveryId) throws DeliveryNotFoundException {
        Delivery delivery = getDelivery(deliveryId);
        DeliveryStartedEvent event = delivery.markPickedUp();
        repository.saveDelivery(delivery);

        domainEventPublisher.publishEvent(event);
    }

    @Transactional
    @Override
    public void onDroneDelivered(DeliveryId deliveryId) throws DeliveryNotFoundException {
        Delivery delivery = getDelivery(deliveryId);
        var event = delivery.markDelivered();
        repository.saveDelivery(delivery);

        domainEventPublisher.publishEvent(event);
    }

    @Transactional
    @Override
    public void onDroneLocationUpdated(DeliveryId deliveryId, String droneId, double latitude, double longitude) throws DeliveryNotFoundException {
        Delivery delivery = getDelivery(deliveryId);
        EtaUpdatedEvent event = delivery.updateDroneLocation(new Location(latitude, longitude));
        repository.saveDelivery(delivery);

        domainEventPublisher.publishEvent(event);
    }

    public Delivery getDelivery(DeliveryId deliveryId) throws DeliveryNotFoundException {
        return repository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException(deliveryId));
    }


    @Override
    @Transactional(readOnly = true)
    public DeliveryStatus getDeliveryStatus(DeliveryId id) throws DeliveryNotFoundException {
        return repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id))
                .getStatus();
    }

    @Override
    @Transactional(readOnly = true)
    public RemainingDuration getTimeLeft(DeliveryId id) throws DeliveryNotFoundException {
        Delivery d = repository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException(id));

        return d.getRemainingDuration();
    }

}
