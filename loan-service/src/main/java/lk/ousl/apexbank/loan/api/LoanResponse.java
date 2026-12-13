package lk.ousl.apexbank.loan.api;

import java.math.BigDecimal;
import java.time.Instant;

import lk.ousl.apexbank.loan.domain.Loan;

public record LoanResponse(Long id, String customerId, BigDecimal amount, int termMonths,
        BigDecimal monthlyInstallment, String status, String reason, Instant createdAt) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getCustomerId(), loan.getAmount(), loan.getTermMonths(),
                loan.getMonthlyInstallment(), loan.getStatus().name(), loan.getReason(), loan.getCreatedAt());
    }
}
