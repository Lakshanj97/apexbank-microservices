package lk.ousl.apexbank.payment.api;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PaymentRequest(
        @NotNull @Pattern(regexp = "[A-Z0-9]{6,34}") String fromAccount,
        @NotNull @Pattern(regexp = "[A-Z0-9]{6,34}") String toAccount,
        @NotNull @DecimalMin("1.00") @DecimalMax("1000000.00") BigDecimal amount) {
}
