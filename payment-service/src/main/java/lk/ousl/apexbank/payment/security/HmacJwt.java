package lk.ousl.apexbank.payment.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.Base64;
import java.util.Map;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.boot.json.JsonParserFactory;

/**
 * Minimal HS256 JSON Web Token signer/verifier using only the JDK.
 *
 * <p>The signing key is a Base64 value of at least 32 bytes that is loaded from AWS
 * Secrets Manager at start-up (property {@code app.jwt.signing-key}). The same secret
 * is shared by the loan service (issues tokens) and the payment service (verifies them).
 */
public class HmacJwt {

    private static final String ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder B64URL = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64URL_DEC = Base64.getUrlDecoder();
    private static final Pattern SAFE_SUBJECT = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final String HEADER = B64URL.encodeToString(
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final byte[] key;
    private final String issuer;
    private final Clock clock;

    public HmacJwt(String base64Key, String issuer, Clock clock) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalStateException("app.jwt.signing-key is not configured");
        }
        this.key = Base64.getDecoder().decode(base64Key.trim());
        if (key.length < 32) {
            throw new IllegalStateException("JWT signing key must be at least 256 bits");
        }
        this.issuer = issuer;
        this.clock = clock;
    }

    /** Issues a token for the subject that expires after ttlSeconds. */
    public String issue(String subject, long ttlSeconds) {
        if (subject == null || !SAFE_SUBJECT.matcher(subject).matches()) {
            throw new IllegalArgumentException("Invalid subject");
        }
        long now = clock.instant().getEpochSecond();
        String payloadJson = "{\"sub\":\"" + subject + "\",\"iss\":\"" + issuer
                + "\",\"iat\":" + now + ",\"exp\":" + (now + ttlSeconds) + "}";
        String payload = B64URL.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = HEADER + "." + payload;
        return signingInput + "." + B64URL.encodeToString(sign(signingInput));
    }

    /** Verifies signature and expiry and returns the subject; throws on any problem. */
    public String verify(String token) {
        if (token == null) {
            throw new InvalidTokenException("Missing token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3 || !HEADER.equals(parts[0])) {
            throw new InvalidTokenException("Malformed token");
        }
        byte[] expected = sign(parts[0] + "." + parts[1]);
        byte[] actual;
        try {
            actual = B64URL_DEC.decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Malformed signature");
        }
        if (!MessageDigest.isEqual(expected, actual)) {
            throw new InvalidTokenException("Bad signature");
        }
        Map<String, Object> claims = JsonParserFactory.getJsonParser()
                .parseMap(new String(B64URL_DEC.decode(parts[1]), StandardCharsets.UTF_8));
        Object exp = claims.get("exp");
        if (!(exp instanceof Number number) || number.longValue() < clock.instant().getEpochSecond()) {
            throw new InvalidTokenException("Token expired");
        }
        return String.valueOf(claims.get("sub"));
    }

    private byte[] sign(String input) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            return mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC not available", e);
        }
    }

    /** Thrown when a token is missing, malformed, tampered with or expired. */
    public static class InvalidTokenException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public InvalidTokenException(String message) {
            super(message);
        }
    }
}
