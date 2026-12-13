package lk.ousl.apexbank.loan.api;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LoanRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,64}") String customerId,
        @NotNull @DecimalMin("1000") BigDecimal amount,
        @Min(3) @Max(60) int termMonths,
        @NotNull @DecimalMin("1") BigDecimal monthlyIncome) {
}
