package lk.ousl.apexbank.payment.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lk.ousl.apexbank.payment.domain.PaymentRepository;
import lk.ousl.apexbank.payment.domain.PaymentService;
import lk.ousl.apexbank.payment.security.JwtAuthFilter;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRepository repository;

    public PaymentController(PaymentService paymentService, PaymentRepository repository) {
        this.paymentService = paymentService;
        this.repository = repository;
    }

    /** 201 for a new payment; 200 with the original payment when the same Idempotency-Key is retried. */
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(@RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestAttribute(JwtAuthFilter.CUSTOMER_ATTRIBUTE) String customerId,
            @Valid @RequestBody PaymentRequest request) {
        if (!idempotencyKey.matches("[A-Za-z0-9_-]{8,64}")) {
            throw new IllegalArgumentException("Idempotency-Key must be 8-64 letters, digits, '-' or '_'");
        }
        var result = paymentService.pay(idempotencyKey, customerId, request.fromAccount(), request.toAccount(),
                request.amount());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(PaymentResponse.from(result.payment()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> get(@PathVariable Long id,
            @RequestAttribute(JwtAuthFilter.CUSTOMER_ATTRIBUTE) String customerId) {
        return repository.findById(id)
                .filter(p -> p.getInitiatedBy().equals(customerId))   // callers only see their own payments
                .map(PaymentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "bad_request", "message", e.getMessage()));
    }
}
