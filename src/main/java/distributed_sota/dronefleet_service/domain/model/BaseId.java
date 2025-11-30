package distributed_sota.dronefleet_service.domain.model;

import common.ddd.ValueObject;

public record BaseId(String id) implements ValueObject {

    public BaseId {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("BaseId cannot be null");

        if (!id.startsWith("BASE_"))
            throw new IllegalArgumentException("BaseId must start with BASE_");
    }

    public static BaseId of(String name) {
        return new BaseId("BASE_" + name.toUpperCase().replace(" ", "_"));
    }

    @Override
    public String toString() {
        return id;
    }
}
