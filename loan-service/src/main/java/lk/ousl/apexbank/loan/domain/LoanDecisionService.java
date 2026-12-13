package lk.ousl.apexbank.loan.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Instant micro-loan decision. Rules (prototype): amount up to LKR 500,000, term 3 to 60
 * months, 18% annual interest, and the monthly installment must not exceed 40% of the
 * declared monthly income.
 */
@Service
public class LoanDecisionService {

    static final BigDecimal MAX_AMOUNT = new BigDecimal("500000");
    static final BigDecimal ANNUAL_RATE = new BigDecimal("0.18");
    static final BigDecimal MAX_DEBT_RATIO = new BigDecimal("0.40");

    private final LoanRepository repository;
    private final Clock clock;

    public LoanDecisionService(LoanRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public Loan apply(String customerId, BigDecimal amount, int termMonths, BigDecimal monthlyIncome) {
        BigDecimal installment = monthlyInstallment(amount, termMonths);
        LoanStatus status;
        String reason;
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            status = LoanStatus.REJECTED;
            reason = "Amount exceeds the micro-loan limit of LKR 500,000";
        } else if (installment.compareTo(monthlyIncome.multiply(MAX_DEBT_RATIO)) > 0) {
            status = LoanStatus.REJECTED;
            reason = "Monthly installment exceeds 40% of monthly income";
        } else {
            status = LoanStatus.APPROVED;
            reason = "Approved instantly (v2)";
        }
        return repository.save(new Loan(customerId, amount, termMonths, installment, status, reason, clock.instant()));
    }

    /** Standard amortised installment: P * r / (1 - (1 + r)^-n), with r the monthly rate. */
    static BigDecimal monthlyInstallment(BigDecimal principal, int months) {
        MathContext mc = MathContext.DECIMAL64;
        BigDecimal r = ANNUAL_RATE.divide(BigDecimal.valueOf(12), mc);
        BigDecimal factor = BigDecimal.ONE.add(r).pow(months, mc);
        BigDecimal installment = principal.multiply(r, mc).multiply(factor, mc)
                .divide(factor.subtract(BigDecimal.ONE), mc);
        return installment.setScale(2, RoundingMode.HALF_UP);
    }
}
