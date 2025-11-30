package distributed_sota.delivery_service.application.dto;

import java.time.Instant;

public record DeliveryRequestDTO(
        String userId,
        double pickupLat,
        double pickupLng,
        double dropoffLat,
        double dropoffLng,
        double weight,
        Instant requestedStart,
        Instant requestedEnd
) {
    public String userId() {return userId;}
    public double pickupLat() {return pickupLat;}
    public double pickupLng() {return pickupLng;}
    public double dropoffLat() {return dropoffLat;}
    public double dropoffLon() {return dropoffLat;}
    public double weight() {return weight;}
    public Instant requestedStart() {return requestedStart;}
    public Instant requestedEnd() {return requestedEnd;}

}
