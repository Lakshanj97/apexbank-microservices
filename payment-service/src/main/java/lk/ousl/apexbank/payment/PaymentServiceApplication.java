package lk.ousl.apexbank.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lk.ousl.apexbank.payment.config.AwsSecretsBootstrap;

@SpringBootApplication
public class PaymentServiceApplication {

    public static void main(String[] args) {
        // Fetch DB credentials and the JWT key from AWS Secrets Manager before Spring starts.
        AwsSecretsBootstrap.load();
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
