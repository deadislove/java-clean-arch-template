# java-clean-arch-template

A Spring Boot template built around Clean Architecture: domain and application logic are plain Java, no Spring or JPA imports, so you can unit-test business rules by just calling `new` on a use case. No application context, no database, no mocking framework needed to get started.

It ships with two working example contexts, **User** and **Product**, running against a real H2/PostgreSQL/MySQL-backed REST API. They're there to prove the layering holds up end to end, not as a business you're supposed to build on — read [`docs/domain.md`](docs/domain.md) before extending them.

The architecture itself (dependency rule, core patterns like `Result<T>`, repository adapters, use cases, `ApiResponse`, and how to add your own bounded context) is covered in [`docs/architecture.md`](docs/architecture.md). Configuration, credentials, logging, and deployment are in [`docs/operations.md`](docs/operations.md).

## Prerequisites

- Java 21 (JDK, not JRE)
- Maven 3.9+
- Docker, if you want to run against PostgreSQL/MySQL instead of the default in-memory H2

If you have more than one JDK installed and Maven resolves to the wrong one (Homebrew's `mvn` can default to whatever `openjdk` is currently linked), set `JAVA_HOME` explicitly before running any command below:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

## Creating a new project from this template

This repo doubles as a Maven Archetype. Clone it, then generate a fresh, renamed project from it in one command:

```
git clone <this-repo-url>
cd java-clean-arch-template
./create-project.sh com.yourcompany your-service com.yourcompany.yourservice
```

That gives you a `your-service/` directory with every package, `pom.xml` coordinate, and app name rewritten: `com.davidskyspace.cleanarch` becomes `com.yourcompany.yourservice` throughout, including the doc files under `docs/`. It's a full working copy, `cd your-service && mvn test` passes immediately, same as this repo.

`create-project.sh` is a wrapper around installing the archetype and calling `mvn archetype:generate`. Run it with no arguments for the full usage, or do both steps by hand if you'd rather not run a script from a cloned repo.

See [`docs/operations.md`](docs/operations.md#creating-a-new-project-from-this-template) for what each `-D` parameter controls, how to refresh the archetype after pulling template changes, and how to version it for a team.

## Running it

```
mvn spring-boot:run
```

Starts on port `3000` against an in-memory H2 database (`spring.profiles.active` defaults to `h2`, see `application.yml`). No setup required.

```
curl -X POST http://localhost:3000/api/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","email":"alice@example.com"}'

curl http://localhost:3000/api/users
curl http://localhost:3000/api/products
```

Every response is wrapped the same way, success or failure:

```json
{"success":true,"data":{"id":1,"username":"alice","email":"alice@example.com"},"errors":null}
```

## Running the tests

```
mvn test
```

Runs the unit tests (use cases, no Spring context), the `@DataJpaTest` repository tests, and the `@SpringBootTest` end-to-end tests. One test (a PostgreSQL integration test using Testcontainers) is tagged `integration` and skipped by default because it needs a Docker daemon:

```
mvn test -Dgroups=integration
```

## Running against PostgreSQL or MySQL

```
docker compose up --build
```

Brings up the app plus Postgres and MySQL containers. The `app` service defaults to the `postgres` Spring profile; edit `docker-compose.yml` to point it at `mysql` instead. Outside Docker Compose, activate a profile directly:

```
SPRING_PROFILES_ACTIVE=postgres DB_HOST=localhost DB_PORT=5432 DB_NAME=cleanarch DB_USERNAME=cleanarch DB_PASSWORD=cleanarch mvn spring-boot:run
```

## Building a jar

```
mvn clean package
java -jar target/java-clean-arch-template-*.jar
```

Or build the container image directly:

```
docker build -t java-clean-arch-template .
```

## Project layout

```
com.davidskyspace.cleanarch/
├── domain/          business entities and repository interfaces, no framework dependencies
├── application/     use cases (one class per operation) and their input/output DTOs
├── infrastructure/  JPA entities, Spring Data repositories, repository adapters, DataSourceFactory
├── interfaces/http/ controllers, request/response DTOs, MapStruct mappers
└── shared/          ApiResponse envelope, global exception handling
```

Full breakdown, including why the mapper layer is split in two and how to add a new bounded context, is in [`docs/architecture.md`](docs/architecture.md).

## Tech stack

Spring Boot 3.3 · Java 21 · Maven · Spring Data JPA/Hibernate · MapStruct · Lombok · H2/PostgreSQL/MySQL · JUnit 5 + Mockito · Testcontainers · Logback

## License

MIT. See [`LICENSE`](LICENSE).
