package distributed_sota.notification_service.application;

import common.hexagonal.InBoundPort;

@InBoundPort
public interface EventListener {
    void onEvent(Object event);
}
