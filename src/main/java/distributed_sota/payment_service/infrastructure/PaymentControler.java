package distributed_sota.payment_service.infrastructure;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import distributed_sota.payment_service.application.PaymentService;
import distributed_sota.payment_service.application.DeliveryNotFoundException;
import distributed_sota.payment_service.application.UserNotFoundException;
import distributed_sota.payment_service.application.PaymentNotFoundException;
import distributed_sota.payment_service.domain.*;

import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentControler {

    private final PaymentService service;

    public PaymentControler(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestParam String userId,
                                                 @RequestParam String deliveryId,
                                                 @RequestParam double amount, @RequestParam String currency) {
        try {
            UserId uid = new UserId(userId);
            DeliveryId did = new DeliveryId(deliveryId);
            Amount amt = new Amount(amount, currency);

            Payment payment = service.onPaymentRequested(did, uid, amt);
            return ResponseEntity.status(HttpStatus.CREATED).body(payment);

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
        PaymentId pid = new PaymentId(paymentId);
        try {
            service.startPayment(pid);
            return ResponseEntity.noContent().build();
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{paymentId}/cancel")
    public ResponseEntity<Void> cancelPayment(@PathVariable String paymentId) {
        PaymentId pid = new PaymentId(paymentId);
        try {
            service.cancelPayment(pid);
            return ResponseEntity.noContent().build();
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment.PaymentState> getPaymentState(@PathVariable String paymentId) {
        PaymentId pid = new PaymentId(paymentId);
        try {
            Payment.PaymentState state = service.getPaymentState(pid);
            return ResponseEntity.ok(state);
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> requestRefund(@PathVariable String paymentId) {
        PaymentId pid = new PaymentId(paymentId);
        try {
            Payment p = service.onRefundRequested(pid);
            service.startRefund(pid);
            return ResponseEntity.ok(p);
        } catch (PaymentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), ex);
        }
    }
}
