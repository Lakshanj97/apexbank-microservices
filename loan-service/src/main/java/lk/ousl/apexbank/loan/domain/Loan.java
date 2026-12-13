package lk.ousl.apexbank.loan.domain;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String customerId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private int termMonths;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyInstallment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LoanStatus status;

    @Column(nullable = false, length = 200)
    private String reason;

    @Column(nullable = false)
    private Instant createdAt;

    protected Loan() {
    }

    public Loan(String customerId, BigDecimal amount, int termMonths, BigDecimal monthlyInstallment,
            LoanStatus status, String reason, Instant createdAt) {
        this.customerId = customerId;
        this.amount = amount;
        this.termMonths = termMonths;
        this.monthlyInstallment = monthlyInstallment;
        this.status = status;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public int getTermMonths() { return termMonths; }
    public BigDecimal getMonthlyInstallment() { return monthlyInstallment; }
    public LoanStatus getStatus() { return status; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
