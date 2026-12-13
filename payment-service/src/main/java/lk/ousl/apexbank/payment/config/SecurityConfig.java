package lk.ousl.apexbank.payment.config;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lk.ousl.apexbank.payment.security.HmacJwt;
import lk.ousl.apexbank.payment.security.JwtAuthFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public HmacJwt hmacJwt(@Value("${app.jwt.signing-key:}") String signingKey, Clock clock) {
        return new HmacJwt(signingKey, "apexbank-loan-service", clock);
    }

    /** Every /api/payments request must carry a valid Bearer token (see JwtAuthFilter#shouldNotFilter). */
    @Bean
    public JwtAuthFilter jwtAuthFilter(HmacJwt jwt) {
        return new JwtAuthFilter(jwt);
    }
}
