package distributed_sota.dronefleet_service.domain;

import common.ddd.ValueObject;

public record Battery(int percent) implements ValueObject {
    public Battery {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("Battery must be between 0 and 100");
    }

    // heuristic: 1 km => 2% battery (exemple configurable)
    public boolean canFly(double requiredKm) {
        int requiredPercent = (int)Math.ceil(requiredKm * 2.0);
        return percent >= requiredPercent;
    }

    public Battery consumePercent(int amount) {
        int newValue = Math.max(0, percent - amount);
        return new Battery(newValue);
    }

    public Battery recharge() { return new Battery(100); }

    public boolean needsRecharge() { return percent < 100; }
}
