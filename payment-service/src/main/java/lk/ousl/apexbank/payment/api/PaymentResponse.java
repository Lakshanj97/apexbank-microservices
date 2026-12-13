package lk.ousl.apexbank.payment.api;

import java.math.BigDecimal;
import java.time.Instant;

import lk.ousl.apexbank.payment.domain.Payment;

public record PaymentResponse(Long id, String idempotencyKey, String initiatedBy, String fromAccount,
        String toAccount, BigDecimal amount, String status, Instant createdAt) {

    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getIdempotencyKey(), p.getInitiatedBy(), p.getFromAccount(),
                p.getToAccount(), p.getAmount(), p.getStatus(), p.getCreatedAt());
    }
}
