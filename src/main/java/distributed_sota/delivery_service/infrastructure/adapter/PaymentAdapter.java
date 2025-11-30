package distributed_sota.delivery_service.infrastructure.adapter;

import distributed_sota.delivery_service.application.exception.PaymentFailedException;
import distributed_sota.delivery_service.application.exception.RefundFailedException;
import distributed_sota.delivery_service.application.port.PaymentPort;
import distributed_sota.delivery_service.application.dto.PaymentRequestDTO;
import distributed_sota.delivery_service.domain.model.DeliveryId;
import distributed_sota.delivery_service.domain.model.Price;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class PaymentAdapter implements PaymentPort {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PaymentAdapter(RestTemplate restTemplate,
                          @Value("${payment.url:http://payment-service/api/payments}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @Override
    public void requestPayment(String userId, DeliveryId deliveryId, Price amount) throws PaymentFailedException {
        PaymentRequestDTO request = new PaymentRequestDTO(
                userId,
                deliveryId.id(),
                amount.amount().doubleValue(),
                amount.currency().toString()
        );

        try {
            restTemplate.postForObject(baseUrl + "/request", request, Void.class);
        } catch (RestClientException e) {
            throw new PaymentFailedException();
        }
    }

    @Override
    public void requestRefund(String userId, DeliveryId deliveryId, Price amount) throws RefundFailedException {
        PaymentRequestDTO request = new PaymentRequestDTO(
                userId,
                deliveryId.id(),
                amount.amount().doubleValue(),
                amount.currency().toString()
        );

        try {
            restTemplate.postForObject(baseUrl + "/refund", request, Void.class);
        } catch (RestClientException e) {
            throw new RefundFailedException();
        }
    }
}
