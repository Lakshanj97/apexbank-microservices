package lk.ousl.apexbank.loan.config;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lk.ousl.apexbank.loan.security.HmacJwt;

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
}
