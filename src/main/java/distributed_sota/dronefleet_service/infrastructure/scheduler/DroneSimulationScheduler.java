package distributed_sota.dronefleet_service.infrastructure.scheduler;

import distributed_sota.dronefleet_service.application.port.DroneTelemetryPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler that triggers simulation steps regularly.
 *
 * Tweak fixedRate to control real time frequency.
 * We simulate 10 minutes per step by default.
 */
@Component
public class DroneSimulationScheduler {

    private final DroneTelemetryPort telemetry;

    public DroneSimulationScheduler(DroneTelemetryPort telemetry) {
        this.telemetry = telemetry;
    }

    // every 10 seconds real time => simulate 10 minutes
    @Scheduled(fixedRate = 10_000)
    public void tick() {
        int minutesSimulated = 10;
        telemetry.simulateStep(minutesSimulated);
    }
}
