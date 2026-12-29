# Sentinel

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A real-time fraud scoring service for card transactions, built in small, tested releases.

A transaction goes in; a risk score, a decision (`AUTHORISE`, `CHALLENGE` or `BLOCK`) and the
reasons come out. The full roadmap is in [PLAN.md](PLAN.md).

**Status:** v0.1.0, a walking skeleton. The build, the tests, the HTTP server and CI work end to end.
Rules-only scoring arrives in v0.2.0.

## Run it

You need Java 21.

```bash
./gradlew run                  # starts on port 4567; set PORT to change it
curl localhost:4567/health     # in a second terminal: {"status":"UP"}
```

Run the tests with `./gradlew test`. The full demo is in [docs/demo/v0.1.md](docs/demo/v0.1.md).

## How the code is organised

Sentinel uses ports and adapters. Dependencies point inward, so the scoring logic can be tested
without a server or a database.

| Package | Holds |
| --- | --- |
| `domain` | Entities and value objects, in pure Java |
| `application` | Use cases, and the interfaces (ports) they need |
| `adapter.in.http` | The HTTP API |
| `adapter.out` | Implementations of the ports, such as Postgres and Redis |
| `config` | Start-up and wiring |
| `training` | Offline model training |

Design decisions are recorded in [docs/adr](docs/adr), and measured numbers in
[docs/results.md](docs/results.md).
