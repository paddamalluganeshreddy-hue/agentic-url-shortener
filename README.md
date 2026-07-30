# AI-Assisted URL Shortener

A Spring Boot 3 URL shortener prototype with H2 persistence, redirect analytics, OpenAPI documentation, and a deliberately reviewable engineering trail.

## Quick start

Prerequisites: Java 21 and Maven 3.9+.

```bash
mvn spring-boot:run
```

The application starts at `http://localhost:8080`.

* Swagger UI: `http://localhost:8080/swagger-ui/index.html`
* H2 console: `http://localhost:8080/h2-console`
* OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Run the verification suite with:

```bash
mvn test
```

## API examples

Create a short link:

```bash
curl -X POST http://localhost:8080/api/v1/urls \
  -H "Content-Type: application/json" \
  -d '{"originalUrl":"https://example.com/articles/engineering"}'
```

The response contains the generated `shortCode` and `shortUrl`. Open `http://localhost:8080/{shortCode}` to receive a 302 redirect. View total-click analytics at `GET /api/v1/urls/{shortCode}/analytics`.

## Architecture

```text
HTTP Controller -> Application Service -> Repository -> H2
                       |       |
                       |       +-> short-code generator
                       +-> validation and domain errors

GET /{code} -> redirect service -> atomic click update -> HTTP 302
```

The domain model is intentionally small:

* `ShortUrl` owns source URL, unique code, timestamps, and click count.
* Controllers expose request/response DTOs only; JPA entities do not cross the API boundary.
* Services own transactions, code-collision retry, and application behavior.
* A global exception handler provides stable, non-leaky error responses.

## Engineering approach and controlled AI usage

AI was used as an implementation accelerator under explicit engineer-owned tasks: scaffold the application layers, generate focused tests, add OpenAPI metadata, and review error paths. Outputs are subject to compilation and test gates before acceptance. No agent has deployment credentials, production access, or authority to approve changes; the engineer owns requirements, source review, and release decisions.

See [docs/engineering-summary.md](docs/engineering-summary.md) for the decomposed plan, scenarios, traceability, risks, validation gates, and limitations.

## Assumptions and deliberate limits

* Generated codes are globally unique and random; custom aliases, expiration, authentication, and multi-tenancy are outside this prototype.
* H2 is suitable for local evaluation only. A production deployment should use a managed relational store plus migrations, observability, rate limiting, and an async analytics pipeline.
* Destination URL validation permits only HTTP(S), reducing redirect abuse but not replacing an organization-specific allow/block list.
