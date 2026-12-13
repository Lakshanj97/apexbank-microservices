package lk.ousl.apexbank.payment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import lk.ousl.apexbank.payment.security.HmacJwt;
import lk.ousl.apexbank.payment.security.JwtAuthFilter;

@SpringBootTest
class PaymentApiTest {

    private static final String BODY = "{\"fromAccount\":\"APEX000001\",\"toAccount\":\"APEX000002\",\"amount\":2500.00}";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private HmacJwt jwt;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(jwtAuthFilter).build();
    }

    @Test
    void paymentWithoutTokenIsRejected() throws Exception {
        mvc.perform(post("/api/payments").header("Idempotency-Key", "key-00000001")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void retriedPaymentIsRecordedOnce() throws Exception {
        String token = "Bearer " + jwt.issue("cust-001", 300);
        mvc.perform(post("/api/payments").header("Authorization", token).header("Idempotency-Key", "key-00000002")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.initiatedBy").value("cust-001"));
        mvc.perform(post("/api/payments").header("Authorization", token).header("Idempotency-Key", "key-00000002")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idempotencyKey").value("key-00000002"));
    }

    @Test
    void sameAccountIsBadRequest() throws Exception {
        String token = "Bearer " + jwt.issue("cust-001", 300);
        mvc.perform(post("/api/payments").header("Authorization", token).header("Idempotency-Key", "key-00000003")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fromAccount\":\"APEX000001\",\"toAccount\":\"APEX000001\",\"amount\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void otherCustomersPaymentIsHidden() throws Exception {
        String owner = "Bearer " + jwt.issue("cust-001", 300);
        String other = "Bearer " + jwt.issue("cust-999", 300);
        String body = mvc.perform(post("/api/payments").header("Authorization", owner)
                .header("Idempotency-Key", "key-00000004").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(get("/api/payments/" + id).header("Authorization", other)).andExpect(status().isNotFound());
        mvc.perform(get("/api/payments/" + id).header("Authorization", owner)).andExpect(status().isOk());
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
