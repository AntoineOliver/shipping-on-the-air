package distributed_sota.delivery_service.infrastructure;

import distributed_sota.delivery_service.application.PaymentFailedException;
import distributed_sota.delivery_service.application.PaymentPort;
import distributed_sota.delivery_service.application.RefundFailedException;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.Price;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class PaymentAdapter implements PaymentPort {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PaymentAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.baseUrl = "http://payment-service/api/payments";
    }

    @Override
    public void requestPayment(DeliveryId deliveryId, Price amount) throws PaymentFailedException {
        var request = new PaymentRequestDTO(deliveryId.id(), amount.toString());
        try {
            restTemplate.postForObject(baseUrl + "/request", request, Void.class);
        } catch (RestClientException e) {
            throw new PaymentFailedException();
        }
    }

    @Override
    public void requestRefund(DeliveryId deliveryId, Price amount) throws RefundFailedException {
        var request = new PaymentRequestDTO(deliveryId.id(), amount.toString());
        try {
            restTemplate.postForObject(baseUrl + "/refund", request, Void.class);
        } catch (RestClientException e) {
            throw new RefundFailedException();
        }
    }

    public record PaymentRequestDTO(
            String deliveryId,
            String amount
    ) { }

}
