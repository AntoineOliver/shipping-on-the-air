package distributed_sota.user_service.infrastructure.adapter;

import distributed_sota.user_service.application.*;
import distributed_sota.user_service.application.DeliveryPort;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Adapter REST du côté User Service pour communiquer avec le Delivery Service.
 * Aucune classe du delivery-service n’est importée → uniquement nos DTOs locaux.
 */
@Component
public class DeliveryAdapter implements DeliveryPort {

    private final RestTemplate restTemplate;
    private final String deliveryServiceBaseUrl = "http://delivery-service/api/deliveries";

    public DeliveryAdapter() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public String createDelivery(DeliveryRequestDTO request) throws Exception {
        try {
            return restTemplate.postForObject(
                    deliveryServiceBaseUrl,
                    request,
                    String.class
            );
        } catch (RestClientException ex) {
            throw new Exception("Error calling Delivery Service (createDelivery)", ex);
        }
    }

    @Override
    public DeliveryStatusDTO getDeliveryStatus(String deliveryId) throws Exception {
        try {
            return restTemplate.getForObject(
                    deliveryServiceBaseUrl + "/" + deliveryId + "/status",
                    DeliveryStatusDTO.class
            );
        } catch (RestClientException ex) {
            throw new Exception("Error calling Delivery Service (getDeliveryStatus)", ex);
        }
    }

    @Override
    public RemainingDurationDTO getRemainingDuration(String deliveryId) throws Exception {
        try {
            return restTemplate.getForObject(
                    deliveryServiceBaseUrl + "/" + deliveryId + "/remaining-time",
                    RemainingDurationDTO.class
            );
        } catch (RestClientException ex) {
            throw new Exception("Error calling Delivery Service (getRemainingDuration)", ex);
        }
    }
}
