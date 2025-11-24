package distributed_sota.delivery_service.domain;

/**
 *
 * Domain event: delivery started
 *
 */
public record DeliveryStarted (DeliveryId id) implements DeliveryEvent {}