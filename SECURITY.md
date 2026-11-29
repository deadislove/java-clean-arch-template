# Security Policy

## Scope

This policy covers the template itself: the Java source under `src/`, the Maven Archetype under `archetype/`, `create-project.sh`, and the build/CI configuration in this repository.

It does **not** cover projects generated from this template. Once `create-project.sh` or `mvn archetype:generate` produces `your-service/`, that project is yours: its dependency versions, its deployment configuration, its credentials (see [`docs/operations.md`](docs/operations.md#credentials)) are no longer tracked against this repo and won't receive fixes from it. Treat a freshly generated project the way you'd treat any new dependency: check its versions against current advisories before you ship it.

## Supported Versions

This is a template, not a versioned library with a support matrix. Only the `main` branch is maintained; there are no backported fixes to older tags.

## Reporting a Vulnerability

Please don't open a public GitHub issue for a suspected vulnerability. Contact Ta-Wei Lin via LinkedIn instead, **https://www.linkedin.com/in/da-wei-lin-689a35107/**, with:

- A description of the issue and its potential impact
- Steps to reproduce, or a minimal example
- Which part of the repo it affects (template code, the archetype/generation process, CI configuration, etc.)

You should get an acknowledgment within a few days. Once the issue is confirmed, a fix will be prepared and a GitHub Security Advisory published before any public disclosure, so there's a window to patch before details are widely known.

## Automated Scanning

This repository runs:

- **CodeQL** static analysis on every push and pull request to `main`, and on a weekly schedule (`.github/workflows/codeql.yml`)
- **Dependabot** version updates for Maven dependencies, GitHub Actions, and the Docker base images, opening PRs automatically when a newer version is available (`.github/dependabot.yml`)

Findings from either tool are triaged the same way as a manually reported issue.
