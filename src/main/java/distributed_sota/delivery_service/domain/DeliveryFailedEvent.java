package distributed_sota.delivery_service.domain;

/**
 *
 * Domain event: delivery failed
 *
 */
public record DeliveryFailedEvent (DeliveryId id, String reason) implements DeliveryEvent {}