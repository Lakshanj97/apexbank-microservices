package lk.ousl.apexbank.loan.domain;

import java.math.BigDecimal;

/** Exposes the package-private formula to tests in other packages. */
public final class LoanDecisionServiceTestAccess {

    private LoanDecisionServiceTestAccess() {
    }

    public static BigDecimal installment(BigDecimal principal, int months) {
        return LoanDecisionService.monthlyInstallment(principal, months);
    }
}
