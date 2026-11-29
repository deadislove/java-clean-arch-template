# Architecture

This is a Spring Boot implementation of Clean Architecture: business logic in `domain` and `application` has no compile-time dependency on Spring, JPA, or HTTP. You can `new` a use case in a plain JUnit test and run it without starting an application context. That property, not the folder names, is the actual point of the structure below.

## The dependency rule

```
interfaces  ──depends on──▶  application  ──depends on──▶  domain
     ▲                                                         ▲
     └──────────────────── infrastructure ────────────────────┘
```

`domain` depends on nothing in this codebase. `application` depends only on `domain`. `infrastructure` and `interfaces` both depend inward on `domain`/`application` but never on each other. Nothing in `domain` or `application` imports `org.springframework.*` (beyond `@Component`/`@RequiredArgsConstructor` for wiring, see the note below) or `jakarta.persistence.*`. If you find yourself importing `jakarta.persistence.Entity` into a class under `domain`, that class is in the wrong layer.

**On the `@Component` annotation in use cases:** strictly, Clean Architecture would keep even DI annotations out of the inner layers. This template compromises: use cases carry `@Component` so Spring can wire them automatically, since fighting Spring's component scan in every bounded context has a worse cost/benefit ratio than the purity it buys. What matters is preserved: a use case's constructor only takes a domain interface, so `new CreateUserUseCase(fakeRepository)` works with zero Spring involvement. That's what `CreateUserUseCaseTest` demonstrates.

## Package map

```
com.davidskyspace.cleanarch/
├── domain/
│   ├── entity/         plain POJOs (User, Product), no annotations, no framework
│   ├── repository/     interfaces only (UserRepository, ProductRepository)
│   └── core/           Result<T>
├── application/
│   ├── usecase/{user,product}/   one class per operation
│   └── dto/{user,product}/       UseCase Input/Output types
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/       JPA @Entity classes, separate from domain entities
│   │   ├── repository/   Spring Data JpaRepository interfaces
│   │   ├── mapper/       MapStruct: JPA entity ↔ domain entity
│   │   └── adapter/      implements domain.repository.*, delegates to Spring Data
│   ├── config/datasource/  DataSourceFactory (profile-selected DataSource @Bean)
│   └── service/           third-party integrations (empty for now, add as needed)
├── interfaces/http/
│   ├── controller/   HTTP-to-use-case translation, no business logic
│   ├── dto/           request/response DTOs with jakarta.validation annotations
│   └── mapper/         MapStruct: request/response DTO ↔ UseCase Input/Output
├── shared/
│   ├── response/   ApiResponse<T>
│   ├── exception/ GlobalExceptionHandler
│   └── logger/     (empty for now; SLF4J + logback-spring.xml already cover this, see package-info)
└── CleanArchApplication.java
```

Two mapper layers exist on purpose and are not interchangeable: `infrastructure/persistence/mapper` never sees an HTTP DTO, and `interfaces/http/mapper` never sees a JPA entity. Collapsing them into one mapper would let a `@RestController` end up holding a reference to a `@Entity` class, which is the coupling these two extra packages exist to prevent.

## Core patterns

### `Result<T>` — errors as values

`domain.core.Result<T>` carries success/failure plus either a value or a list of error strings. Business failures (validation, "not found", conflicting state) flow through return values, not exceptions. Exceptions are reserved for genuinely unexpected conditions: the kind `GlobalExceptionHandler` catches because nothing below it knew how to produce a sensible `Result`.

```java
Result<User> result = userRepository.createUser(user);
if (result.isFailure()) {
    return Result.fail(result.getErrors());
}
```

This buys two things: a use case's success and failure paths are both visible in its method signature, and testing a failure path never requires asserting on a thrown exception's message string.

### Repository interface in `domain`, implementation in `infrastructure`

`UserRepository` (the interface) lives in `domain.repository` and is written in terms of domain entities only. `UserRepositoryAdapter` (`infrastructure/persistence/adapter`) implements it, and internally talks to `UserJpaRepository`, a plain `JpaRepository<UserJpaEntity, Long>` that Spring Data generates. The adapter's job is entirely translation: domain entity in, JPA entity out, and back.

This split is what makes the database swappable without touching `application`. Changing `UserRepositoryAdapter`'s internals (or writing a second adapter backed by a different store entirely) doesn't require touching `CreateUserUseCase`, because the use case only ever saw the `UserRepository` interface.

### One class per use case

`CreateUserUseCase`, `GetUserUseCase`, `GetUsersUseCase`, `UpdateUserUseCase`, `DeleteUserUseCase`: each is a single-purpose class with one public `execute(...)` method. That's more files than a single `UserService` with five methods would produce, and the tradeoff is intentional: each use case's dependencies are visible in its constructor, each one is independently testable without the others' mocks in scope, and adding a sixth operation never touches a class that already does five other things.

### `ApiResponse<T>` — one HTTP envelope

Controllers never branch on success/failure manually. `ApiResponse.from(result)` unwraps a `Result<T>` into a `ResponseEntity`, defaulting failures to `400 Bad Request`. Lookups by ID (`GET /{id}`, `PUT /{id}`, `DELETE /{id}`) pass an explicit override, `ApiResponse.from(result, HttpStatus.NOT_FOUND)`, because a missing resource and a validation failure are different kinds of failure and deserve different status codes. See `UserController` for both call shapes side by side.

Validation failures that never reach a use case at all (a malformed request body caught by `@Valid`) are caught by `GlobalExceptionHandler` and shaped into the same envelope, so API consumers see one response format regardless of where the rejection happened.

### `DataSourceFactory` — explicit profile-to-datasource mapping

Spring Boot's idiomatic answer to "support three databases" is `spring.datasource.*` properties per profile, letting `DataSourceAutoConfiguration` build the bean for you. `DataSourceFactory` (`infrastructure/config/datasource`) does it explicitly instead: one `@Bean` per `@Profile("h2"|"postgres"|"mysql")`, each constructing a `DataSource` by hand. Defining the bean yourself disables the autoconfigured one for that profile.

The tradeoff: more code than letting autoconfiguration handle it, in exchange for the database selection being a single file you can open and read rather than configuration-by-convention. Activate a profile with `SPRING_PROFILES_ACTIVE=postgres` (or `-Dspring.profiles.active=postgres`); connection details come from `DB_URL`/`DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USERNAME`/`DB_PASSWORD`, same variable names across all three profiles. See `application.yml` for the per-profile defaults.

### Mapping: MapStruct, two mappers per context

`UserEntityMapper` and `ProductEntityMapper` (persistence) and `UserRequestMapper` and `ProductRequestMapper` (HTTP) are MapStruct interfaces: `@Mapper(componentModel = "spring")` with no method bodies. MapStruct generates the implementation at compile time; nothing is reflective or runtime-configured. If a field is renamed on one side without a matching change on the other, it's a compile error, not a production surprise.

## Testing strategy

Three layers of test exist in `src/test`, each exercising a different amount of the stack:

| Layer | Example | What it proves |
|---|---|---|
| Use case unit test | `CreateUserUseCaseTest`, `CreateProductUseCaseTest` | Business logic is correct, with Mockito standing in for `UserRepository`/`ProductRepository`. No `@SpringBootTest`, no Spring context starts at all. |
| Repository integration test | `UserRepositoryAdapterTest` | The adapter's JPA mapping and queries work, using `@DataJpaTest` against an embedded H2 instance. |
| End-to-end test | `UserControllerE2ETest` | A real HTTP request round-trips through the whole stack, via `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `TestRestTemplate`. |

A fourth test, `ProductRepositoryAdapterIntegrationTest`, runs the adapter against a real PostgreSQL container via Testcontainers and is tagged `@Tag("integration")`. It's excluded from the default `mvn test` run (`maven-surefire-plugin` is configured with `excludedGroups=integration` in `pom.xml`) because it requires a Docker daemon. Run it explicitly with:

```
mvn test -Dgroups=integration
```

## Build and deployment

Maven only, no multi-module split. `Dockerfile` is a two-stage build: `maven:3.9-eclipse-temurin-21` compiles and packages the jar, then `eclipse-temurin:21-jre-alpine` runs it, so the shipped image doesn't carry a JDK or a Maven install. `docker-compose.yml` adds Postgres and MySQL services with health checks, wired to the `postgres` Spring profile by default (swap `SPRING_PROFILES_ACTIVE` to `mysql` and point `depends_on` at the `mysql` service to use the other one).

## Adding a new bounded context

To add a context (call it `Order`) following the same shape as `User`/`Product`:

1. **`domain`**: add `entity/Order.java` (plain POJO) and `repository/OrderRepository.java` (interface, domain types only).
2. **`application`**: add `dto/order/` (Create/Update Input, Get Output with a `fromDomain` factory) and `usecase/order/` (one class per operation, constructor-injected with `OrderRepository`).
3. **`infrastructure`**: add `persistence/entity/OrderJpaEntity.java`, `persistence/repository/OrderJpaRepository.java` (`extends JpaRepository<OrderJpaEntity, Long>`), `persistence/mapper/OrderEntityMapper.java` (MapStruct), and `persistence/adapter/OrderRepositoryAdapter.java` (implements `domain.repository.OrderRepository`).
4. **`interfaces`**: add `http/dto/order/` (request DTOs with `jakarta.validation` annotations, a response DTO), `http/mapper/OrderRequestMapper.java` (MapStruct), and `http/controller/OrderController.java`.
5. Write the use case unit tests first. They don't need steps 3 or 4 to exist yet, which is the benefit of the layering.

If any of these steps feels like it requires reaching into `User` or `Product` to make `Order` work, something is coupled that shouldn't be: contexts in this architecture don't know about each other.
