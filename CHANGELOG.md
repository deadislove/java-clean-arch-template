# Changelog

All notable changes to this project are documented here.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project uses [Semantic Versioning](https://semver.org/); see [CONTRIBUTING.md](CONTRIBUTING.md#versioning) for what that means given this repo has two independently versioned artifacts (the template itself and the Maven Archetype under `archetype/`).

## [Unreleased]

## [1.0.0] - 2026-11-29

Initial release.

### Architecture

- Four-layer Clean Architecture split: `domain`, `application`, `infrastructure`, `interfaces`, with `domain`/`application` free of Spring and JPA imports
- `Result<T>` error-as-value type for business failures
- Repository interfaces in `domain`, JPA-backed adapters in `infrastructure`
- One use case class per operation
- `ApiResponse<T>` HTTP envelope and a global exception handler
- `DataSourceFactory` with explicit per-profile `DataSource` beans for H2, PostgreSQL, and MySQL
- MapStruct for both persistence (JPA entity ↔ domain entity) and HTTP (DTO ↔ use case input/output) mapping, Lombok for boilerplate

### Reference bounded contexts

- `User` and `Product`, each with full CRUD through a REST controller

### Testing

- JUnit 5 + Mockito unit tests for use cases, no Spring context
- `@DataJpaTest` repository adapter tests
- `@SpringBootTest` end-to-end controller tests
- A Testcontainers-backed PostgreSQL integration test, tagged `integration` and excluded from the default `mvn test` run

### Project generation

- `archetype/`: a Maven Archetype that generates an independent, renamed project from this template
- `create-project.sh`: one-command wrapper around installing the archetype and calling `mvn archetype:generate`

### Deployment

- Multi-stage `Dockerfile` (Maven build stage, JRE runtime stage)
- `docker-compose.yml` with PostgreSQL and MySQL services and health checks

### Documentation

- `README.md`, `docs/architecture.md`, `docs/domain.md`, `docs/operations.md`

### Project governance and CI

- `CODE_OF_CONDUCT.md`, `CONTRIBUTING.md`, `SECURITY.md`, MIT `LICENSE`
- GitHub Actions: build-and-test, an archetype generate-and-test smoke test, a separate Testcontainers integration job, CodeQL scanning, and Dependabot for Maven/Docker/GitHub Actions dependencies
