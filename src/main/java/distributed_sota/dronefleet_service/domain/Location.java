package distributed_sota.dronefleet_service.domain;

import common.ddd.ValueObject;

public record Location(double latitude, double longitude) implements ValueObject {

    public Location {
        if (latitude < -90 || latitude > 90)
            throw new IllegalArgumentException("Invalid latitude");
        if (longitude < -180 || longitude > 180)
            throw new IllegalArgumentException("Invalid longitude");
    }

    public double distanceTo(Location other) {
        double R = 6371.0; // Earth radius in km
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);

        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(Math.toRadians(latitude))
                * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(dLon/2) * Math.sin(dLon/2);

        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
