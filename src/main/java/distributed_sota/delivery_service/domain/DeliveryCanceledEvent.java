package distributed_sota.delivery_service.domain;

/**
 *
 * Domain event: delivery canceled
 *
 */
public record DeliveryCanceledEvent (DeliveryId id, boolean refundNeeded) implements DeliveryEvent {}