package lk.ousl.apexbank.loan.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lk.ousl.apexbank.loan.domain.LoanDecisionService;
import lk.ousl.apexbank.loan.domain.LoanRepository;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanDecisionService decisionService;
    private final LoanRepository repository;

    public LoanController(LoanDecisionService decisionService, LoanRepository repository) {
        this.decisionService = decisionService;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> apply(@Valid @RequestBody LoanRequest request) {
        var loan = decisionService.apply(request.customerId(), request.amount(), request.termMonths(),
                request.monthlyIncome());
        return ResponseEntity.status(HttpStatus.CREATED).body(LoanResponse.from(loan));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponse> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(LoanResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<LoanResponse> byCustomer(@RequestParam String customerId) {
        return repository.findByCustomerIdOrderByIdDesc(customerId).stream().map(LoanResponse::from).toList();
    }
}
