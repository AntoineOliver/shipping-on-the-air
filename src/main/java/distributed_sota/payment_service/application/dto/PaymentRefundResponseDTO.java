package distributed_sota.payment_service.application;

public record PaymentRefundResponseDTO(
        String paymentId,
        String status
) {}
