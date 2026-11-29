# Operations Guide

[`architecture.md`](./architecture.md) explains how the code is shaped. This document covers what you need to actually run it somewhere: configuration, profiles, credentials, logging, and the handful of ways this breaks in practice.

## Creating a new project from this template

This repository is itself a Maven Archetype, rooted at `archetype/`. You don't fork or copy files by hand.

### The one-command way

```
git clone <this-repo-url>
cd java-clean-arch-template
./create-project.sh com.yourcompany your-service com.yourcompany.yourservice
```

`create-project.sh` is a thin wrapper: it installs the archetype into your local Maven repository (idempotent, safe to run every time, a no-op if nothing changed) and then calls `mvn archetype:generate` with the right coordinates, so you don't type the flags below by hand. Run it with no arguments, or `-h`, to see the full parameter list, including the optional output directory and version.

| Argument | Controls |
|---|---|
| `groupId` | the generated project's Maven `groupId` |
| `artifactId` | the generated project's Maven `artifactId`, jar name, `spring.application.name`, log file name, and the `docker build -t` tag used in its own docs |
| `package` | the generated project's Java base package: every `.java` file under `src/main` and `src/test` gets this package instead of `com.davidskyspace.cleanarch` |
| `outputDir` (optional, 4th arg) | where to create `<artifactId>/`, defaults to the current directory |
| `version` (optional, 5th arg) | the generated project's initial Maven version, defaults to `0.1.0-SNAPSHOT` |

This produces a `your-service/` directory that is a complete, independent project: no dependency on this repo, no shared Maven module, nothing left pointing back at `java-clean-arch-template`. `cd your-service && mvn test` passes immediately, same 11 tests, same layering, just under your coordinates. From there it's a normal Spring Boot project; everything else in this guide and in `docs/architecture.md` / `docs/domain.md` applies to it directly (those two docs get copied and re-templated into the generated project too).

Drop the two example bounded contexts (`User`, `Product`) once you understand the pattern. See [`domain.md`](./domain.md#what-to-do-with-this) for why they shouldn't be extended in place.

### The manual way

If you'd rather not run a script from a cloned repo, or you're on a platform without a POSIX shell, do what the script does yourself:

```
cd java-clean-arch-template/archetype
mvn install

cd /path/to/where/you/want/the/new/project
mvn archetype:generate \
  -DarchetypeGroupId=com.davidskyspace \
  -DarchetypeArtifactId=java-clean-arch-archetype \
  -DarchetypeVersion=1.0.0 \
  -DgroupId=com.yourcompany \
  -DartifactId=your-service \
  -Dversion=0.1.0-SNAPSHOT \
  -Dpackage=com.yourcompany.yourservice \
  -DinteractiveMode=false
```

### Updating the archetype

Both paths resolve the archetype from your local Maven repository, not from the checkout directly. `mvn archetype:generate` has no idea the template changed unless something re-installs it. `create-project.sh` handles this for you on every run. Doing it manually: re-run `mvn install` inside `archetype/` after pulling template changes. If you're maintaining a fork or publishing this template for a team, bump the `<version>` in `archetype/pom.xml` on template changes and have consumers point `-DarchetypeVersion` at the new one, the same way you'd version any other shared artifact.

## Configuration reference

Every setting is an environment variable with a default baked into `application.yml`, so the app runs with zero configuration (H2, port 3000) and every value is overridable in any other environment.

| Variable | Default | Used by |
|---|---|---|
| `SERVER_PORT` | `3000` | all profiles |
| `SPRING_PROFILES_ACTIVE` | `h2` | selects `h2`, `postgres`, or `mysql`, see below |
| `DB_URL` | profile-specific, see below | `DataSourceFactory` |
| `DB_HOST` | `localhost` | only read when building the default `DB_URL` for `postgres`/`mysql` |
| `DB_PORT` | `5432` (postgres) / `3306` (mysql) | same as above |
| `DB_NAME` | `cleanarch` | same as above |
| `DB_USERNAME` | `sa` (h2) / `cleanarch` (postgres, mysql) | `DataSourceFactory` |
| `DB_PASSWORD` | empty (h2) / `cleanarch` (postgres, mysql) | `DataSourceFactory` |
| `LOG_DIR` | `logs` | `logback-spring.xml` rolling file appender |

`DB_URL` is the one override that supersedes the others: set it directly and `DB_HOST`/`DB_PORT`/`DB_NAME` are never consulted, because they only exist as building blocks for the *default* URL string in `application.yml`. If you're pointing at a managed database with a connection string your cloud provider already generated, set `DB_URL` and leave the rest alone.

## Profile selection

`SPRING_PROFILES_ACTIVE` does two things at once: it picks which `@Bean` in `DataSourceFactory` runs (see [`architecture.md`](./architecture.md#datasourcefactory--explicit-profile-to-datasource-mapping)), and it picks which `spring.config.activate.on-profile` block in `application.yml` supplies the connection defaults. The two are meant to be edited together: if you add a fourth database, you add both a `@Bean` and a YAML block for the same profile name, not one or the other.

```
# local, no database setup required
mvn spring-boot:run

# against a real Postgres
SPRING_PROFILES_ACTIVE=postgres DB_HOST=localhost DB_PORT=5432 DB_NAME=cleanarch DB_USERNAME=cleanarch DB_PASSWORD=cleanarch mvn spring-boot:run
```

## Running with Docker Compose

```
docker compose up --build
```

Starts the app plus Postgres and MySQL containers with health checks, so the app doesn't try to connect before the database is ready. The `app` service is wired to `SPRING_PROFILES_ACTIVE=postgres` in `docker-compose.yml`; switch it to `mysql` and repoint `depends_on` at the `mysql` service if that's what you want running.

This is a local/dev convenience, not a deployment artifact: it bakes `cleanarch`/`cleanarch` credentials directly into the compose file. Don't take this file as-is into any shared environment; see **Credentials** below.

## Building something you can deploy

```
mvn clean package
java -jar target/java-clean-arch-template-*.jar
```

or, for a container image:

```
docker build -t java-clean-arch-template .
```

`Dockerfile` is a two-stage build (`maven:3.9-eclipse-temurin-21` to compile, `eclipse-temurin:21-jre-alpine` to run), so the image you ship doesn't carry a JDK or Maven. The app listens on port 3000 inside the container regardless of what you map it to on the host.

## Credentials

`DB_PASSWORD` (and `DB_USERNAME`) are read from the environment at startup. Nothing in this codebase has a hardcoded production credential, and nothing should ever be added that does. `docker-compose.yml`'s `cleanarch`/`cleanarch` values are fine for a laptop; anywhere else, inject them from whatever your platform already uses for secrets (Kubernetes `Secret`, Docker Swarm secret, AWS Secrets Manager / Parameter Store, Vault, etc.) rather than setting them as plain environment variables in a deployment manifest checked into version control.

If you need the app to read a secret from a file instead of an environment variable (common with Kubernetes-mounted secrets or Docker secrets under `/run/secrets`), that's a change to how `DataSourceFactory` resolves `username`/`password`: point `@Value` at a property backed by `spring.config.import` or read the file path yourself. The template doesn't do this out of the box because the right mechanism depends on where you're deploying.

## Logging

Logback writes to both stdout (`CONSOLE` appender) and a rolling file (`ROLLING_FILE` appender) under `${LOG_DIR}`, see `logback-spring.xml`. The file appender rotates daily or at 50MB, whichever comes first, keeps 30 days of history, and caps total size at 1GB. In a container, `LOG_DIR` defaults to `logs` relative to the working directory, which disappears when the container does. If you need log retention, either mount a volume at that path or, more commonly for containerized deployments, drop the file appender entirely and rely on stdout plus whatever your platform's log collector does (the console appender is already there for that case).

## Health and readiness

There's no Spring Boot Actuator in this template; no `/actuator/health` endpoint exists today. If your deployment target needs a liveness/readiness probe, add `spring-boot-starter-actuator` and wire the probe to `/actuator/health`; that's a deliberate omission to keep the dependency list minimal, not an oversight to work around.

## Troubleshooting

**Build fails with `java.lang.ExceptionInInitializerError: com.sun.tools.javac.code.TypeTag` or similar during `maven-compiler-plugin:compile`.** Maven is running on a JDK that Lombok's annotation processor doesn't support yet (this surfaces on brand-new JDK releases before Lombok catches up). Check `mvn -v`. If "Java version" doesn't say 21, your shell's default `JAVA_HOME` is pointing somewhere else. Fix it for the current session:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
```

**`mvn test -Dgroups=integration` hangs or fails immediately.** That test run needs a Docker daemon (Testcontainers pulls and starts a real Postgres container). Confirm `docker ps` works before blaming the test.

**App starts but every request to a `postgres`/`mysql` profile fails with a driver or connection error.** Confirm the profile that activated matches the database that's actually reachable. `SPRING_PROFILES_ACTIVE` and the `DB_*` variables have to agree with each other and with what's actually running. The log line `The following 1 profile is active: "..."` on startup tells you what Spring Boot thinks is active, which is the first thing to check.
