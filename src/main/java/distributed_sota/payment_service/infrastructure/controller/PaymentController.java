package distributed_sota.payment_service.infrastructure.controller;

import distributed_sota.payment_service.application.dto.*;
import distributed_sota.payment_service.application.exception.*;
import distributed_sota.payment_service.application.port.*;
import distributed_sota.payment_service.domain.model.*;
import distributed_sota.payment_service.infrastructure.mapper.PaymentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> createPayment(@RequestBody PaymentRequestDTO request) {
        try {
            Payment p = service.onPaymentRequested(
                    request.deliveryId(),
                    request.userId(),
                    request.toDomainAmount()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(PaymentMapper.toResponseDto(p));
        } catch (UserNotFoundException | DeliveryNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{paymentId}/start")
    public ResponseEntity<Void> startPayment(@PathVariable String paymentId) {
        try {
            service.startPayment(new PaymentId(paymentId));
            return ResponseEntity.noContent().build();
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{paymentId}/cancel")
    public ResponseEntity<Void> cancelPayment(@PathVariable String paymentId) {
        try {
            service.cancelPayment(new PaymentId(paymentId));
            return ResponseEntity.noContent().build();
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment.PaymentState> getPaymentState(@PathVariable String paymentId) {
        try {
            Payment.PaymentState state = service.getPaymentState(new PaymentId(paymentId));
            return ResponseEntity.ok(state);
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Void> requestRefund(@PathVariable String paymentId) {
        try {
            service.onRefundRequested(new PaymentId(paymentId));
            service.startRefund(new PaymentId(paymentId));
            return ResponseEntity.noContent().build();
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }
}
