# Contributing

Thanks for considering a contribution. This project is maintained by Ta-Wei Lin; by submitting a pull request you agree to license your contribution under the project's [MIT license](LICENSE).

Before changing anything, read [`docs/architecture.md`](docs/architecture.md) and [`docs/domain.md`](docs/domain.md). Most review feedback on this repo comes down to one of those two documents; reading them first saves a round trip.

## Setup

- Java 21 (JDK)
- Maven 3.9+
- Docker, only needed for the Testcontainers-tagged integration test and for `docker compose`

If `mvn -v` doesn't report Java 21 (common when multiple JDKs are installed and a package manager links a newer one by default), fix `JAVA_HOME` before doing anything else:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
```

## Running things locally

```
mvn test                       # unit + @DataJpaTest + e2e tests (what CI runs)
mvn test -Dgroups=integration  # adds the Testcontainers Postgres test, needs Docker
mvn spring-boot:run             # starts the app on :3000 against H2
```

See [`docs/operations.md`](docs/operations.md) for running against Postgres/MySQL, Docker Compose, and the full environment variable reference.

## This repo has two copies of the source

`archetype/src/main/resources/archetype-resources/` is a near-duplicate of `src/`, `docs/`, and `README.md`, with package names and a few identifiers swapped for Maven Archetype placeholders (`${package}`, `${artifactId}`, and so on). It's what `./create-project.sh` hands to new projects.

**If your change touches anything under `src/`, `docs/`, or `README.md`, mirror the equivalent edit into the archetype copy.** There's no build step that does this for you yet. After mirroring, regenerate and test a sample project to confirm the copy still works:

```
cd archetype && mvn install
cd /tmp && /path/to/repo/create-project.sh com.example sanity-check com.example.sanitycheck
cd sanity-check && mvn test
```

CI runs this same round trip on every PR (see `.github/workflows/ci.yml`), so a forgotten or broken sync will fail the build, but catching it locally first is faster than waiting on CI.

One thing worth knowing if you touch the archetype copy directly: the archetype's templating engine (Velocity) chokes on Spring-style `${property:default}` placeholders because the colon isn't valid inside its own reference syntax. Where the archetype copy wraps something in `#[[ ... ]]#`, that's intentional, it tells Velocity to pass that text through unparsed. Don't remove those wrappers without testing a regeneration.

## Code conventions

- Keep the dependency rule intact: `domain` and `application` don't import Spring or JPA. If you're adding something to one of those packages and reaching for an `org.springframework.*` or `jakarta.persistence.*` import, it probably belongs in `infrastructure` or `interfaces` instead.
- Business failures are `Result<T>` return values, not thrown exceptions. Reserve exceptions for genuinely unexpected failures.
- One class per use case, one responsibility per adapter. See [`docs/architecture.md`](docs/architecture.md#adding-a-new-bounded-context) for the pattern a new bounded context should follow.
- Prefer no comments. Where one exists, it should explain something non-obvious (a constraint, a tradeoff, a reason), not restate what the code already says.
- New behavior gets a test at the layer it belongs to: pure use case logic gets a Mockito-based unit test with no Spring context; persistence changes get a `@DataJpaTest`; anything touching the HTTP contract gets an end-to-end test.

## Versioning

This repo has two version numbers that don't move together:

- The root `pom.xml` version is the template's own version. Bump it for changes to the reference app itself: the `User`/`Product` example code, shared patterns (`Result<T>`, `ApiResponse<T>`, etc.), docs, or CI.
- `archetype/pom.xml`'s version is what `-DarchetypeVersion` and `create-project.sh` resolve against. Bump it specifically when the archetype copy under `archetype-resources/` changes, since that's the only thing that affects what a newly generated project looks like. Changing `archetype-resources/` without bumping this version means `mvn archetype:generate` keeps producing the old output until someone runs `mvn install` against the new one.

Both follow [Semantic Versioning](https://semver.org/): MAJOR is something that breaks an existing adopter's expectations (a renamed core class, a changed package layout, a `create-project.sh` argument that no longer means what it used to); MINOR is a backward-compatible addition (a new bounded context example, a new CI check, new docs); PATCH is a fix that doesn't change behavior anyone should be relying on.

Release tags are `vMAJOR.MINOR.PATCH` against the root `pom.xml` version (e.g. `v1.0.0`). Update [`CHANGELOG.md`](CHANGELOG.md) alongside any version bump.

## Submitting a change

1. Open an issue first for anything bigger than a small fix, so the approach can be discussed before the code is written.
2. Keep pull requests focused. A bug fix doesn't need to carry an unrelated refactor along with it.
3. Make sure `mvn test` passes locally, and run the archetype sync check above if you touched anything that's duplicated into `archetype/`.
4. Describe what changed and why in the PR description; the diff already shows what changed.
