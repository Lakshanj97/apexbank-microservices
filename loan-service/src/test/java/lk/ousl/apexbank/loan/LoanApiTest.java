package lk.ousl.apexbank.loan;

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

@SpringBootTest
class LoanApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void affordableLoanIsApproved() throws Exception {
        mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                .content("{\"customerId\":\"cust-001\",\"amount\":100000,\"termMonths\":12,\"monthlyIncome\":60000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.monthlyInstallment").value(9168.00));
    }

    @Test
    void unaffordableLoanIsRejected() throws Exception {
        mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                .content("{\"customerId\":\"cust-002\",\"amount\":100000,\"termMonths\":12,\"monthlyIncome\":15000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void invalidRequestReturns400() throws Exception {
        mvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                .content("{\"customerId\":\"bad id!\",\"amount\":10,\"termMonths\":1,\"monthlyIncome\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownLoanReturns404() throws Exception {
        mvc.perform(get("/api/loans/999999")).andExpect(status().isNotFound());
    }

    @Test
    void tokenEndpointIssuesBearerToken() throws Exception {
        mvc.perform(post("/api/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"customerId\":\"cust-001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }
}
