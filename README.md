# Joukou Authentication API

A Spring Boot service providing enterprise-grade authentication and authorization for the Joukou platform. Features include user registration, login, JWT access and refresh tokens, token blacklisting on logout, and OpenAPI/Swagger documentation.

## Table of contents
- Getting started
- Requirements
- Quick run (development)
- Configuration
- API overview
- Security & JWT
- CORS & Local development
- Swagger / OpenAPI (Authorize header)
- Logout flow details
- Common troubleshooting
- Example curl
- Recommended improvements
- Contributing
- License

## Getting started

### Requirements
- Java 17+ (or the project's configured Java version)
- Maven 3.6+ (or Gradle if the project uses it)
- PostgreSQL or a chosen database (H2/In-memory DB permitted for dev)
- A secrets store or environment variables for sensitive configuration

### Quick run (development)
1. Set required environment variables (example for Unix):
```bash
export APP_JWT_SECRET="$(openssl rand -base64 64)"
export APP_JWT_EXPIRATION_MS=900000
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/joukou
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
```

2. Build and run:
- Maven:
```bash
mvn clean package
java -jar target/joukou-auth-*.jar
```
- Or run directly from your IDE.

3. Open Swagger UI:
- http://localhost:8080/swagger-ui.html or http://localhost:8080/swagger-ui/index.html

## Configuration

Application properties (example keys used in the codebase):

- **app.jwt.secret** — JWT signing secret (use environment variable or secret manager). Use a 256-bit+ random secret, preferably base64 encoded.
- **app.jwt.expiration-ms** — Access token TTL in milliseconds (recommended `900000` for 15 minutes).
- **spring.datasource.\*** — JDBC URL, username, password.
- Other standard Spring Boot properties for logging, server.port, etc.

Recommended environment variable mapping:
- `APP_JWT_SECRET` -> `app.jwt.secret`
- `APP_JWT_EXPIRATION_MS` -> `app.jwt.expiration-ms`

Do NOT commit secrets to source control.

## API overview

Base path: `/api/v1/auth`

Primary endpoints:
- `POST /api/v1/auth/register`  
  Registers a new user. Request body: `RegisterRequest { email, password, ... }`. Success: `201 Created` with `AuthResponse { accessToken, refreshToken, message }`.

- `POST /api/v1/auth/login`  
  Authenticates user credentials. Request body: `LoginRequest { email, password }`. Success: `200 OK` with `AuthResponse`.

- `POST /api/v1/auth/refresh`  
  Exchanges a valid refresh token for a new access token and refresh token. Request body: `RefreshTokenRequest { refreshToken }`. Success: `200 OK` with `AuthResponse`.

- `POST /api/v1/auth/logout`  
  Invalidates the access token by adding it to a blacklist so it cannot be used further. Requires `Authorization: Bearer <token>`. Success: `204 No Content`.

All endpoints are documented with OpenAPI annotations and available in Swagger UI.

## Security & JWT

- Access tokens are short lived (recommended 15 minutes).
- Refresh tokens are longer lived (recommended 7 days) and should be stored securely.
- Tokens are signed using `app.jwt.secret`. For enterprise deployments consider asymmetric signing (RSA/ECDSA) to support third-party validation and key rotation.
- Logout implementation relies on a blacklist store (Redis or database recommended) which the `JwtAuthenticationFilter` consults on each request to reject blacklisted tokens.

## CORS & Local development

To allow requests from a local frontend (example `http://localhost:3000`), enable a permissive CORS policy in development:

- Configure a `WebMvcConfigurer` bean:
```java
registry.addMapping("/**")
        .allowedOrigins("http://localhost:3000")
        .allowedMethods("*")
        .allowedHeaders("*")
        .allowCredentials(true);
```

- Enable CORS in Spring Security:
```java
http.cors(Customizer.withDefaults());
```

Tighten CORS in staging/production to allowed origins only.

## Swagger / OpenAPI (Authorize header)

- OpenAPI security scheme is declared in `OpenApiConfig` with name `"Bearer Authentication"` (HTTP bearer, JWT).
- Use the Swagger UI "Authorize" dialog and paste the token (either `Bearer <token>` or just the token depending on UI behaviour) to have `Authorization` automatically attached to requests.
- If Swagger-generated curl or try-it-out omits `Authorization`, ensure:
  - Global or operation-level `SecurityRequirement` references the security scheme name.
  - You clicked **Authorize** and supplied a token in the UI.

## Logout flow details

- Controller expects `Authorization` header: `Bearer <token>`.
- Controller extracts and passes the raw JWT to `authService.logout(jwtToken)`.
- `authService.logout` should:
  - Persist the token identifier (`jti`) or full token into a blacklist store with expiry equal to token remaining TTL.
  - Optionally invalidate related refresh tokens.
- `JwtAuthenticationFilter` must check the blacklist during authentication and reject blacklisted tokens (treat them as invalid/unauthenticated).

## Common troubleshooting

- `403` or `401` from `/api/v1/auth/logout` in Swagger:
  - Swagger UI did not attach the `Authorization` header. Click **Authorize** and supply token.
  - Operation not marked as secured by OpenAPI (add `SecurityRequirement` globally or per operation).
  - `JwtAuthenticationFilter` rejects request before controller; ensure filter allows public endpoints or handles authentication correctly.

- Missing `UserDetailsService` bean injection:
  - Ensure you provide a bean implementing `UserDetailsService` and register it with `@Service` or as a `@Bean` in a `@Configuration` class.

- CORS errors in browser:
  - Ensure `WebMvcConfigurer.addCorsMappings` includes the frontend origin.
  - Ensure `http.cors(Customizer.withDefaults())` is enabled in security config.

- Token still valid after logout:
  - Confirm the token is correctly saved to the blacklist with proper key (`jti` or token) and that `JwtAuthenticationFilter` checks blacklist on each request.
  - Ensure blacklist entry TTL matches token expiration so blacklisted tokens expire from storage automatically.

## Example curl

- Register:
```bash
curl -i -X POST "http://localhost:8080/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"SecurePass123!"}'
```

- Login:
```bash
curl -i -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"SecurePass123!"}'
```

- Logout:
```bash
curl -i -X POST "http://localhost:8080/api/v1/auth/logout" \
  -H "Authorization: Bearer <your-jwt-here>"
```

## Recommended improvements

- Use Redis for blacklist storage to make token revocation fast and distributed.
- Implement token identifiers (`jti`) and store `jti` instead of full token string.
- Add rotation for refresh tokens and revoke old refresh tokens on use.
- Integrate with a secrets manager (Azure Key Vault, AWS Secrets Manager) for `app.jwt.secret`.
- Consider switching to RSA/ECDSA for better key rotation and cross-service validation.
- Add monitoring for suspicious login/logout patterns and token abuse.

## Contributing

- Follow standard Git branching and pull request process.
- Run tests and linters before submitting.
- Do not commit secrets or production configuration.

## License

This project is licensed under Apache 2.0 as declared in OpenAPI metadata.
