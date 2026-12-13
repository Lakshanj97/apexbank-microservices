package lk.ousl.apexbank.payment.security;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Rejects requests without a valid HS256 Bearer token and exposes the caller as a request attribute. */
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String CUSTOMER_ATTRIBUTE = "authenticatedCustomerId";
    private static final String BEARER = "Bearer ";

    private final HmacJwt jwt;

    public JwtAuthFilter(HmacJwt jwt) {
        this.jwt = jwt;
    }

    /** Only the payment API is protected; Actuator health stays open for the load balancer. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !(path.equals("/api/payments") || path.startsWith("/api/payments/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER)) {
            reject(response, "Missing Bearer token");
            return;
        }
        try {
            request.setAttribute(CUSTOMER_ATTRIBUTE, jwt.verify(header.substring(BEARER.length())));
        } catch (HmacJwt.InvalidTokenException e) {
            reject(response, e.getMessage());
            return;
        }
        chain.doFilter(request, response);
    }

    private static void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"unauthorized\",\"message\":\"" + message + "\"}");
    }
}
