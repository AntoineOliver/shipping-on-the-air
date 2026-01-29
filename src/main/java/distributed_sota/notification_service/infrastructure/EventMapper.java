package distributed_sota.notification_service.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    private final ObjectMapper mapper = new ObjectMapper();

    public <T> T map(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (Exception e) {
            throw new RuntimeException("Failed to map event", e);
        }
    }

    public String extractType(String json) {
        try {
            return mapper.readTree(json).get("type").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract event type", e);
        }
    }
}
