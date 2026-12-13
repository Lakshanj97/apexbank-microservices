# ApexBank microservices on AWS (EEI6369 Mini Project, Group 38)

Case Study 1 (Banking & FinTech) re-platformed from Azure to AWS: the legacy lending/payment
monolith is split into two Spring Boot microservices that run on **Amazon ECS Fargate** behind an
**Application Load Balancer**, read their secrets from **AWS Secrets Manager**, store data in
**Amazon RDS for PostgreSQL** and are released by a **GitHub Actions DevSecOps pipeline**
(Maven tests, SonarCloud gate, Trivy gate, Amazon ECR, rolling ECS deploy).

| Service | Paths (via ALB) | Data |
|---|---|---|
| loan-service | `POST /api/auth/token`, `POST /api/loans`, `GET /api/loans/{id}`, `GET /api/loans?customerId=` | `loan_db` |
| payment-service | `POST /api/payments` (Bearer JWT + `Idempotency-Key`), `GET /api/payments/{id}` | `payment_db` |

No secret is stored in code or properties files: at start-up each service reads the secrets named
in `APP_SECRET_IDS` (database URL/user/password and the JWT signing key) using its ECS task role.

## Build and test locally
```
mvn -B clean verify          # Java 17, Maven 3.9; tests use in-memory H2
mvn -B -pl loan-service -am package -DskipTests && docker build --build-arg SERVICE=loan-service -t loan-service .
```

## Demo calls (replace ALB with the load balancer DNS name)
```
curl -s -X POST http://ALB/api/auth/token -H "Content-Type: application/json" -d '{"customerId":"cust-001"}'
curl -s -X POST http://ALB/api/loans -H "Content-Type: application/json" \
     -d '{"customerId":"cust-001","amount":100000,"termMonths":12,"monthlyIncome":60000}'
curl -s -X POST http://ALB/api/payments -H "Authorization: Bearer TOKEN" -H "Idempotency-Key: pay-0001" \
     -H "Content-Type: application/json" -d '{"fromAccount":"APEX000001","toAccount":"APEX000002","amount":2500}'
```

## Repository layout
- `loan-service/`, `payment-service/`: Spring Boot 4.1 / Java 17 services
- `Dockerfile`: runtime-only, non-root (UID 10001) JRE Alpine image holding the JAR tested by the pipeline
- `.github/workflows/devsecops.yml`: CI/CD pipeline
- `infra/`: least-privilege IAM policies (replace `ACCOUNT_ID`)
- `loadtest/spike.sh`: salary-day traffic spike used to demonstrate auto scaling
