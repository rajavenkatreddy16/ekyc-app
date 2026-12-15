# eKYC Verification Service (POC)

This is a Spring Boot 3 based Proof-of-Concept backend for Digital eKYC & Biometric Verification.

Quick start:

1. Configure MySQL and update `src/main/resources/application.yml` with your DB credentials.
2. Build: mvn clean install
3. Run: mvn spring-boot:run

Swagger UI: http://localhost:8080/swagger-ui.html

Note: File uploads are stored under `${user.home}/ekyc/uploads` by default.
