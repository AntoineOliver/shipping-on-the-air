package distributed_sota.delivery_service.domain;

/**
 *
 * Domain event: delivery completed
 *
 */
public record DeliveryCompletedEvent (DeliveryId id) implements DeliveryEvent {}