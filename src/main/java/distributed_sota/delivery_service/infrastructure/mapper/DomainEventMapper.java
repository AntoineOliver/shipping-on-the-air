package distributed_sota.delivery_service.infrastructure.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import distributed_sota.delivery_service.domain.event.DeliveryEvent;
import distributed_sota.dronefleet_service.domain.DroneEvent;
import distributed_sota.payment_service.domain.PaymentEvent;
import org.springframework.stereotype.Component;

@Component
public class DomainEventMapper {

    private final ObjectMapper objectMapper;

    public DomainEventMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Sérialise un domain event en JSON string avec un champ "type".
     */
    public String toJson(Object event) {
        try {
            ObjectNode node = objectMapper.valueToTree(event);
            node.put("type", event.getClass().getSimpleName());
            return objectMapper.writeValueAsString(node);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize event", e);
        }
    }

    /**
     * Désérialise selon le champ "type" minimal (ex: DeliveryCreatedEvent).
     * NOTE: ajoute ici les mappings concrets de tes events.
     */
    public Object fromJson(String json) {
        try {
            ObjectNode node = (ObjectNode) objectMapper.readTree(json);
            String type = node.get("type").asText();
            switch (type) {
                // adapte les classes réelles
                case "DeliveryCreatedEvent":
                case "DeliveryCompletedEvent":
                case "DeliveryFailedEvent":
                    return objectMapper.treeToValue(node, DeliveryEvent.class);
                case "DroneAssignedEvent":
                case "DroneLocationUpdatedEvent":
                case "DroneCannotBeAssignedEvent":
                    return objectMapper.treeToValue(node, DroneEvent.class);
                case "PaymentSucceededEvent":
                case "PaymentFailedEvent":
                case "PaymentInitiatedEvent":
                    return objectMapper.treeToValue(node, PaymentEvent.class);
                default:
                    // fallback generic map
                    return objectMapper.treeToValue(node, Object.class);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event", e);
        }
    }
}
