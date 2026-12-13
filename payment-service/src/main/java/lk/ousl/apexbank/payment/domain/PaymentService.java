package lk.ousl.apexbank.payment.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Records P2P payments exactly once per idempotency key. */
@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final Clock clock;

    public PaymentService(PaymentRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Result of a payment request: the payment and whether this call created it. */
    public record Result(Payment payment, boolean created) {
    }

    @Transactional
    public Result pay(String idempotencyKey, String customerId, String fromAccount, String toAccount,
            BigDecimal amount) {
        Optional<Payment> existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return new Result(existing.get(), false);
        }
        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("fromAccount and toAccount must differ");
        }
        try {
            Payment saved = repository.saveAndFlush(new Payment(idempotencyKey, customerId, fromAccount, toAccount,
                    amount, "COMPLETED", clock.instant()));
            return new Result(saved, true);
        } catch (DataIntegrityViolationException race) {
            // a concurrent retry with the same key won the race: return its payment
            return new Result(repository.findByIdempotencyKey(idempotencyKey).orElseThrow(), false);
        }
    }
}
