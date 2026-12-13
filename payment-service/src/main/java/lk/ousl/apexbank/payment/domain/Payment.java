package lk.ousl.apexbank.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Client-supplied key: a retried request can never create a second payment. */
    @Column(nullable = false, unique = true, length = 64)
    private String idempotencyKey;

    @Column(nullable = false, length = 64)
    private String initiatedBy;

    @Column(nullable = false, length = 34)
    private String fromAccount;

    @Column(nullable = false, length = 34)
    private String toAccount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(nullable = false)
    private Instant createdAt;

    protected Payment() {
    }

    public Payment(String idempotencyKey, String initiatedBy, String fromAccount, String toAccount,
            BigDecimal amount, String status, Instant createdAt) {
        this.idempotencyKey = idempotencyKey;
        this.initiatedBy = initiatedBy;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getInitiatedBy() { return initiatedBy; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
