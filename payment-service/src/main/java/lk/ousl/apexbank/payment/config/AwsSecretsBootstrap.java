package lk.ousl.apexbank.payment.config;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.json.JsonParserFactory;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

/**
 * Loads secrets from AWS Secrets Manager BEFORE Spring starts.
 *
 * <p>APP_SECRET_IDS holds a comma-separated list of secret names, for example
 * {@code apexbank/loan-service/db,apexbank/jwt-signing-key}. Each secret is a JSON object
 * whose keys are Spring property names ({@code spring.datasource.password},
 * {@code app.jwt.signing-key} ...). Every key is set as a JVM system property, which
 * Spring ranks above application.yaml, so no secret is ever written in a properties file.
 *
 * <p>Credentials come from the ECS task IAM role (default AWS credentials chain); no
 * access keys exist in the container. Only key NAMES are logged, never values.
 * When APP_SECRET_IDS is not set (local run, unit tests) nothing is loaded.
 */
public final class AwsSecretsBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AwsSecretsBootstrap.class);

    private AwsSecretsBootstrap() {
    }

    public static void load() {
        String ids = System.getenv("APP_SECRET_IDS");
        if (ids == null || ids.isBlank()) {
            log.info("APP_SECRET_IDS not set: skipping AWS Secrets Manager");
            return;
        }
        try (SecretsManagerClient client = SecretsManagerClient.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build()) {
            for (String raw : ids.split(",")) {
                String secretId = raw.trim();
                if (secretId.isEmpty()) {
                    continue;
                }
                String json = client.getSecretValue(r -> r.secretId(secretId)).secretString();
                Map<String, Object> values = JsonParserFactory.getJsonParser().parseMap(json);
                values.forEach((key, value) -> System.setProperty(key, String.valueOf(value)));
                log.info("Loaded secret '{}' from AWS Secrets Manager (keys: {})", secretId, values.keySet());
            }
        }
    }
}
