package lk.ousl.apexbank.loan.api;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lk.ousl.apexbank.loan.security.HmacJwt;

/**
 * Demo token endpoint. In production the mobile app would sign in through an identity
 * provider (for example Amazon Cognito); here it issues a short-lived token signed with
 * the key held in AWS Secrets Manager so the payment service can verify the caller.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final long TTL_SECONDS = 900;

    private final HmacJwt jwt;

    public AuthController(HmacJwt jwt) {
        this.jwt = jwt;
    }

    public record TokenRequest(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,64}") String customerId) {
    }

    @PostMapping("/token")
    public Map<String, Object> token(@Valid @RequestBody TokenRequest request) {
        return Map.of("accessToken", jwt.issue(request.customerId(), TTL_SECONDS),
                "tokenType", "Bearer", "expiresIn", TTL_SECONDS);
    }
}
