package distributed_sota.user_service.application;

import common.hexagonal.OutBoundPort;

@OutBoundPort
public interface DeliveryPort {

    String createDelivery(DeliveryRequestDTO request) throws Exception;

    DeliveryStatusDTO getDeliveryStatus(String deliveryId) throws Exception;

    RemainingDurationDTO getRemainingDuration(String deliveryId) throws Exception;
}
