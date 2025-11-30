package distributed_sota.dronefleet_service.domain.model;

import common.ddd.ValueObject;

public record DroneId(String id) implements ValueObject {

    private static final String PREFIX = "D-";

    public DroneId {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("DroneId cannot be null");
        if (!id.startsWith(PREFIX))
            throw new IllegalArgumentException("DroneId must start with " + PREFIX);
    }

    public static DroneId of(int number) {
        return new DroneId(PREFIX + String.format("%05d", number));
    }

    @Override
    public String toString() {
        return id;
    }
}
