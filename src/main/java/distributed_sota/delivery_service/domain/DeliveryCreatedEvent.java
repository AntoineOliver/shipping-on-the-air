package distributed_sota.delivery_service.domain;

import java.util.Optional;

/**
 *
 * Domain event: delivery created
 *
 */
public record DeliveryCreatedEvent (DeliveryId id) implements DeliveryEvent {}