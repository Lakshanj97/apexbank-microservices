package lk.ousl.apexbank.loan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import lk.ousl.apexbank.loan.domain.LoanDecisionServiceTestAccess;

class LoanDecisionServiceTest {

    @Test
    void installmentUsesAmortisationFormula() {
        assertEquals(new BigDecimal("9168.00"), LoanDecisionServiceTestAccess.installment(new BigDecimal("100000"), 12));
        assertEquals(new BigDecimal("14977.23"), LoanDecisionServiceTestAccess.installment(new BigDecimal("300000"), 24));
    }
}
