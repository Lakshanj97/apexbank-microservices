package lk.ousl.apexbank.loan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lk.ousl.apexbank.loan.config.AwsSecretsBootstrap;

@SpringBootApplication
public class LoanServiceApplication {

    public static void main(String[] args) {
        // Fetch DB credentials and the JWT key from AWS Secrets Manager before Spring starts.
        AwsSecretsBootstrap.load();
        SpringApplication.run(LoanServiceApplication.class, args);
    }
}
