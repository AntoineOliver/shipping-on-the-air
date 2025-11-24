package distributed_sota.delivery_service.application;

public record DeliveryCreatedDTO(
        String deliveryId,
        String status
) { }
