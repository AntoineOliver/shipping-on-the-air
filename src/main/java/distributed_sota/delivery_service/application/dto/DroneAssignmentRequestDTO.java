package distributed_sota.delivery_service.application.dto;

public record DroneAssignmentRequestDTO(String id, double latituded, double longituded, double latitude,
                                        double longitude, double value, String deliveryId) { }
