# Sentinel

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

Sentinel is a real-time fraud scoring service for card transactions, written in Java.

When someone pays by card, the bank has a fraction of a second to decide whether the payment is
genuine. Sentinel is designed to make that decision. It takes a transaction and returns:

- a **risk score** between 0 (safe) and 1 (almost certainly fraud)
- a **decision**: `AUTHORISE` the payment, `CHALLENGE` the customer to prove who they are, or `BLOCK` it
- the **reasons** behind the decision, so that a person can check it

> **Current release: v0.1.0.** This release is the foundation — the service starts, reports its health,
> and is tested on every change. It does not score transactions yet.

## Contents

- [Getting started](#getting-started)
- [API](#api)
- [Configuration](#configuration)
- [Architecture](#architecture)
- [Testing](#testing)
- [Tech stack](#tech-stack)
- [Design decisions](#design-decisions)
- [Release notes](#release-notes)
- [Licence](#licence)

## Getting started

You need Java 21 and Git. You don't need to install Gradle, because the included wrapper downloads the
right version.

1. Clone the repository:

   ```bash
   git clone https://github.com/FTFaruque/sentinel.git
   cd sentinel
   ```

2. Build the project and run the tests:

   ```bash
   ./gradlew build
   ```

3. Start the service. It keeps running until you press Ctrl+C:

   ```bash
   ./gradlew run
   ```

4. In a second terminal, check that it is up:

   ```bash
   curl localhost:4567/health
   ```

   ```json
   {"status":"UP"}
   ```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## API

| Method | Path | Returns |
| --- | --- | --- |
| `GET` | `/health` | `200` and `{"status":"UP"}` when the service is running |

## Configuration

| Environment variable | Default | Purpose |
| --- | --- | --- |
| `PORT` | `4567` | Port the HTTP server listens on |

For example, `PORT=8080 ./gradlew run` starts the service on port 8080.

## Architecture

Sentinel uses ports and adapters, also known as hexagonal architecture. The fraud logic sits in the
middle and knows nothing about HTTP or storage. Anything it needs from outside is described by an
interface (a port), and an adapter implements that interface with a real technology.

```mermaid
flowchart LR
    client([Client]) -->|HTTP| http[adapter.in.http]
    http --> application[application]
    application --> domain[domain]
    out[adapter.out] -->|implements the ports of| application
    config[config] -.->|creates and connects| http
    config -.->|creates and connects| out
```

Dependencies always point towards the domain. This means that:

- the fraud logic can be tested in milliseconds, without a server or a database
- a technology can be replaced by rewriting one adapter, without touching the fraud logic

| Package | Responsibility | In v0.1.0 |
| --- | --- | --- |
| `domain` | Entities and value objects, in pure Java | Empty |
| `application` | Use cases, and the ports they need | Empty |
| `adapter.in.http` | The HTTP API | Server and `/health` |
| `adapter.out` | Implementations of the ports | Empty |
| `config` | Start-up, configuration and wiring | `Main` |
| `training` | Offline model training | Empty |

All packages are under `com.sentinel` in [src/main/java](src/main/java/com/sentinel).

## Testing

Sentinel is developed test-first. Each behaviour starts as a failing test, which is committed before the
code that makes it pass, so the commit history shows how each feature was built.

The tests are written in [Spock](https://spockframework.org/). HTTP tests start the real server on a free
port and send it real requests.

| Command | What it does |
| --- | --- |
| `./gradlew test` | Runs all the tests |
| `./gradlew test --tests '*HealthEndpointSpec'` | Runs one test class |
| `./gradlew build` | Compiles, tests and packages the service |

After a run, the full report is in `build/reports/tests/test/index.html`.

GitHub Actions runs `./gradlew build` on every pull request and every push to `main`.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Java 21 |
| HTTP | SparkJava 2.9 |
| Tests | Spock 2.4 on Groovy 4 |
| Build | Gradle 9 |
| CI | GitHub Actions |

## Design decisions

Significant choices are written up as short architecture decision records, covering the context, the
decision and its downsides:

- [1. Use SparkJava for the HTTP layer](docs/adr/0001-use-sparkjava-for-http.md)

## Release notes

### v0.1.0: Walking skeleton (1 January 2027)

The first release proves that the build, tests, HTTP server and CI work together.

- Gradle project on Java 21, with Spock tests
- `GET /health` endpoint
- `PORT` environment variable to change the default port
- GitHub Actions workflow that builds and tests every change
- Decision record on the choice of SparkJava

To try it step by step, follow the [v0.1.0 demo](docs/demo/v0.1.md).

Every release is listed on the [releases page](https://github.com/FTFaruque/sentinel/releases), and all
changes are in the [changelog](CHANGELOG.md).

## Licence

Sentinel is released under the [MIT licence](LICENSE).
