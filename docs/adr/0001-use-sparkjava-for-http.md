# 1. Use SparkJava for the HTTP layer

Date: 2026-12-29 · Status: accepted

## Context

Sentinel needs a small HTTP API: a health check now, `POST /score` next, and a handful of read
endpoints later. The candidates were SparkJava, Javalin and Spring Boot.

## Decision

Use SparkJava 2.9.4 (`com.sparkjava:spark-core`). It is a micro web framework and has nothing to do
with Apache Spark. A route is one line, there is no dependency injection container to learn, and it
matches the stack this project is practising for.

All SparkJava code stays inside `adapter.in.http`. The domain and application layers never import it.

## Consequences

- SparkJava is effectively unmaintained: its last release was in 2022. It also brings in Jetty 9.4,
  which has reached the end of community support, so dependency scanners are likely to flag it.
- For a real production service I would choose Javalin or Spring Boot instead.
- Because the framework is confined to one adapter, replacing it means rewriting that package and
  its integration specs, not the scoring logic.
