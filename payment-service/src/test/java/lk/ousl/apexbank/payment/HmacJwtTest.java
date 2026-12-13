package lk.ousl.apexbank.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import lk.ousl.apexbank.payment.security.HmacJwt;

class HmacJwtTest {

    private static final String KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
    private static final Instant NOW = Instant.parse("2026-12-14T00:00:00Z");

    private final HmacJwt jwt = new HmacJwt(KEY, "test", Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void issuedTokenVerifies() {
        assertEquals("cust-001", jwt.verify(jwt.issue("cust-001", 60)));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwt.issue("cust-001", 60);
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");
        assertThrows(HmacJwt.InvalidTokenException.class, () -> jwt.verify(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        String token = jwt.issue("cust-001", 60);
        HmacJwt later = new HmacJwt(KEY, "test", Clock.fixed(NOW.plusSeconds(120), ZoneOffset.UTC));
        assertThrows(HmacJwt.InvalidTokenException.class, () -> later.verify(token));
    }

    @Test
    void shortKeyIsRefused() {
        assertThrows(IllegalStateException.class, () -> new HmacJwt("AAAA", "test", Clock.systemUTC()));
    }
}
