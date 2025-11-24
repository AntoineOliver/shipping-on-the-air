package distributed_sota.delivery_service.application;

public record CreateDeliveryCommand(
        String deliveryId,
        String userId,
        double pickupLat,
        double pickupLng,
        double dropoffLat,
        double dropoffLng
) { }
