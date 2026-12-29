# Sentinel: Iterative Build Plan

29 Dec 2026 · FTFaruque

## How this plan works

You build a working, rules-only fraud scorer in the first two releases, then grow it one small, demoable release at a time until it is the full Sentinel. There are 13 releases, from v0.1.0 to v1.0.0.

- **Every release works.** Each one ends with a tagged version on GitHub, a short demo you can run from a clean clone, and release notes. Where it makes sense, each also records one measured number, such as latency, PR-AUC or throughput.
- **Ports and adapters make the iterations cheap.** The MVP runs on in-memory adapters. Later releases plug in Postgres, Redis, a model, Kafka and an LLM behind the same interfaces. The core logic and its unit tests barely change, and that is a good interview story in itself.
- **Small chunks all the way down.** One release is one GitHub milestone. A milestone holds a handful of issues. Each issue is one short-lived branch and one pull request, and each pull request is a few red, green, refactor commit cycles.
- **Your original plan is still the reference.** Its sections on tools and versions (7), local infrastructure (8), the schema (9), Redis structures (10), decision logic (11) and pitfalls (14) still apply. This plan replaces its phase-by-phase roadmap (12). It also adds releases for the analyst console, LLM explanations, the cloud deploy and the distributed upgrade.
- **Keep the history honest.** Commit as you actually work: don’t backdate commits or rewrite history to look tidier. Commit dates are visible, and a real history of small steps is more convincing than a perfect one.

## Release map

The MVP is done at v0.2.0: a transaction goes in, a decision and its reasons come out. Every release after that adds one capability, and the last column shows which job-description skills it puts on your CV.

![Diagram: A working rules-only MVP by v0.2, then one upgrade per release to v1.0 (Sentinel roadmap · 4 stages, 13 releases)](images/chart-3464efd4693bbbdc.png)

+ 1\. Working MVP (highlighted) · v0.1 to v0.2 · v0.1 Skeleton + CI · v0.2 Rules-only MVP
+ 2\. Real data · v0.3 to v0.4 · v0.3 Postgres audit · v0.4 Redis signals
+ 3\. ML and product
  + v0.5 to v0.9
  + v0.5 ML model
  + v0.6 Observability
  + v0.7 Retraining
  + v0.8 Analyst console
  + v0.9 LLM explainer
+ 4\. Scale and ship
  + v0.10 to v1.0
  + v0.10 K8s + GCP
  + v0.11 Kafka events
  + v0.12 Chaos + scale
  + v1.0 Write-up
+ MVP done: a transaction in, a decision and its reasons out
+ 1\. Working MVP → 2. Real data
+ 2\. Real data → 3. ML and product
+ 3\. ML and product → 4. Scale and ship

Stages 1 and 2 give you something that works and survives a restart; stages 3 and 4 add the ML, the product and the scale that the job descriptions ask for.

| Release | Theme | What it adds | Demo at the end | Skills it adds |
| --- | --- | --- | --- | --- |
| v0.1.0 | Walking skeleton | Gradle, Spock, SparkJava, `GET /health`, GitHub Actions CI | Green CI badge; `curl /health` | Java, Git, CI/CD, testing |
| v0.2.0 | **MVP: rules-only scoring** | Domain core, leakage-safe features, rules engine, `POST /score`, in-memory audit | Three curls return AUTHORISE, CHALLENGE and BLOCK with reasons | TDD, OOP, design patterns |
| v0.3.0 | Postgres and audit | Flyway, jOOQ, Postgres repositories, append-only audit, Docker Compose | Restart the service; past decisions are still there | SQL, relational databases, Docker |
| v0.4.0 | Real-time signals | Redis velocity, new-device and impossible-travel features, a hard rule, degraded mode | An impossible-travel payment is blocked even when everything else looks safe | NoSQL (Redis), low latency |
| v0.5.0 | ML model | Labelled dataset, temporal split, XGBoost, PR-AUC, model version in every audit row | Results table on held-out later data | ML, Python, pandas, statistics |
| v0.6.0 | Production basics | Metrics, structured logs, readiness, rate limiting, first k6 load test | Grafana dashboard and a baseline p99 figure | Observability, performance |
| v0.7.0 | Model lifecycle | Model registry, nightly retrain, promotion rules | Two model versions; the audit shows which one decided | MLOps, data pipelines |
| v0.8.0 | Analyst console | React and TypeScript review queue; analyst labels feed the retrain | Label a decision in the browser and see it used in training | TypeScript, React, JavaScript, HTML/CSS |
| v0.9.0 | LLM explanations | Plain-English explanation of each decision, checked against the audit record | Explanation in the console plus an evaluation report | LLMs/GenAI |
| v0.10.0 | Kubernetes and cloud | Container image, k3d manifests, autoscaler, probes, Cloud Run demo | Replicas rise under load; public demo URL | Docker, Kubernetes, GCP |
| v0.11.0 | Distributed event path | Kafka topics by account, consumer groups, idempotent writes, outbox | Replay a dataset slice through three consumers; counts match exactly | Kafka, distributed systems, microservices |
| v0.12.0 | Resilience and scale | Chaos tests with Toxiproxy, scaling test, backpressure, bottleneck fix | Scaling chart and chaos findings in the results | System design, reliability |
| v1.0.0 | Write-up | README as an engineering blog post, architecture diagrams, demo video | Pinned repo and a 2-minute demo | Communication |

## Git and GitHub workflow

The history should show small, tested steps, so every change goes issue, then branch, then pull request, then merge, and every release ends in a tag.

**Repository setup (in v0.1.0).** Add `README.md`, `PLAN.md` (this plan), `CHANGELOG.md` in the Keep a Changelog format, `docs/adr/` for decision records, `docs/results.md` for measured numbers, a licence and a `.gitignore`. Turn on branch protection for `main`: pull requests only, and CI must pass.

**Issues and milestones.** One milestone per release, named after it (`v0.2.0 MVP`). Write each issue as one behaviour with acceptance criteria as checkboxes, for example “Score a transaction: `POST /score` returns a score and decision; malformed JSON returns 400”. A GitHub Projects board with To do, In progress and Done shows the plan moving.

**Branches.** Short-lived branches off `main`, one per issue: `feat/12-decision-policy`, `fix/31-velocity-window`. Keep `main` green and releasable at all times.

**Commits.** Use Conventional Commits, and make the TDD loop visible as separate commits:

```
test(policy): add failing spec mapping scores to decisions
feat(policy): implement DecisionPolicy with fixed thresholds
refactor(policy): read thresholds from config
```

Other prefixes: `fix`, `docs`, `build`, `ci`, `perf`, `chore`. Reference the issue in the pull request, not in every commit.

**Pull requests.** Use a short template: what and why, how it was tested, how to try it (the curl or screenshot), and `Closes #12`. Merge with a merge commit or rebase-merge, not squash. Squash merging collapses your red, green and refactor commits into one and erases the TDD evidence. Review your own pull request before merging: read the diff and leave a comment on anything you would question in someone else’s code.

**Tags and releases.** When a milestone’s issues are closed, update `CHANGELOG.md`, tag with `git tag -a v0.2.0 -m "MVP: rules-only scoring"`, push the tag, and publish a GitHub Release. Its notes cover what’s new, how to run the demo, and a Numbers section for anything measured.

**CI grows with the project.** v0.1 runs build and unit tests. v0.3 adds Testcontainers (GitHub’s Ubuntu runners have Docker). v0.6 adds coverage with JaCoCo and Dependabot. v0.8 adds the front-end tests. v0.10 builds and pushes the container image to GitHub Container Registry.

**Decision records.** Write a one-page ADR whenever you choose something you would have to defend in an interview: why SparkJava, why XGBoost, what happens when Redis is down, why idempotent writes. They take ten minutes each and become your interview notes.

## Definition of done for every release

A release is finished only when someone else could clone the repo at that tag and see it work. Check these before tagging:

- Every new behaviour was driven by a failing test committed before the code, and CI is green.
- A clean clone runs with the README’s “Run it” steps (`./gradlew run` until v0.3, then `docker compose up`).
- `docs/demo/vX.Y.md` lists the exact commands for the release demo and what they should print.
- `CHANGELOG.md` is updated, the tag is pushed and the GitHub Release has notes.
- Any number you measured (latency, PR-AUC, throughput, failover time) is in `docs/results.md`, with the date, machine and dataset.
- Any decision you would have to defend has an ADR.
- No secrets, API keys or personal data are in the repo, including in test fixtures.
- The domain and application layers still import nothing from the adapters.

## Stages 1 and 2: a working MVP, then real data (v0.1 to v0.4)

### v0.1.0 Walking skeleton

**Goal:** prove the toolchain end to end before writing any fraud logic.

**Issues:**

- Gradle project with the wrapper, Java 21 and the package layout from section 6 of your original plan.
- Spock `2.4-groovy-4.0` with one trivial passing spec.
- SparkJava app with `GET /health` returning `{"status":"UP"}`.
- GitHub Actions workflow that builds and tests on every push and pull request.
- Repository files and branch protection (see the workflow section).

**Tests first:** an integration spec that starts Spark on a random port and expects 200 and the JSON body from `/health`.

**Demo:** green CI badge in the README; `./gradlew run`, then `curl localhost:4567/health`.

### v0.2.0 MVP: rules-only scoring, in memory

**Goal:** a transaction goes in and a decision comes out, with the reasons recorded. No database, no model: just Java. Many fraud teams start with rules, so this is a real minimum product, not a toy.

**Issues:**

- Domain: `Money` (long minor units plus currency, never a double), `RiskScore` bounded to 0 to 1, `Decision`, and `DecisionPolicy` with thresholds from config.
- Ports `TransactionRepository` and `AuditLog`, each with an in-memory adapter.
- Pure feature builders that take the customer’s prior transactions as an argument: amount against the customer’s average, and velocity (count and sum in a rolling window).
- Soft rules (velocity over threshold, amount far above average) and a `RulesEngine` that returns a soft score and a hard-block flag.
- `ScoreTransactionService` and `POST /score` with JSON in and out; a clear 400 for malformed or incomplete input.
- `GET /decisions/{transactionRef}`, so the audit record is visible. The analyst console reuses it later.
- `samples/` folder with JSON transactions for the demo.

**Tests first:**

- `DecisionPolicy` with a `where:` table across the threshold edges.
- `Money` rejects mixing currencies.
- Velocity counts only prior transactions inside the window, and ignores a transaction from the future (the leakage test).
- Each rule alone, then the engine’s aggregation.
- Service paths: authorise, challenge, block, and a cold-start customer with no history.
- HTTP: missing fields return 400 with a helpful message, not 500.

**Demo:** three curls from `samples/` return AUTHORISE, CHALLENGE and BLOCK, and `GET /decisions/...` shows which rules fired.

### v0.3.0 Postgres and an append-only audit

**Goal:** decisions survive a restart, and the audit can never be edited.

**Issues:**

- `docker-compose.yml` with Postgres 17.
- Flyway migrations, numbered in the order you build them: `V1` accounts and merchants, `V2` card transactions with the account-and-time index, `V3` decision audit. Fraud labels and the model registry come in later releases.
- jOOQ code generation (Open Source Edition only) wired to run after Flyway.
- `JooqTransactionRepository` (history before a cutoff time) and `JooqAuditLog` (insert only), configured with HikariCP from environment variables.
- A database role with INSERT-only rights on the audit table.

**Tests first (Testcontainers):** the history query respects both the account and the time boundary; an audit row can be written and read back; an UPDATE on the audit table fails under the service’s role.

**Demo:** score a transaction, restart the service, and fetch the same decision. The in-memory adapters stay for fast unit tests.

### v0.4.0 Real-time signals with Redis

**Goal:** fast features that do not hit Postgres on every request, and a hard rule that overrides everything.

**Issues:**

- Redis in Compose; `RedisVelocityStore` using sorted sets and window trimming; a device set per account; a cached profile hash with a TTL (structures as in section 10 of your original plan).
- New features: new device, and impossible travel (distance between two transactions divided by the time between them). This needs a \`V4\` migration adding latitude and longitude to transactions.
- Rules: impossible travel is hard and forces BLOCK; a new device is soft.
- A feature snapshot saved as JSON in each audit row.
- Degraded mode: if Redis is unreachable, recompute from Postgres or apply conservative defaults, and mark the decision as degraded in the audit.

**Tests first:**

- Redis sliding window with a controllable clock: old entries are trimmed (Testcontainers).
- Impossible travel as a `where:` table of distances and times.
- A hard rule forces BLOCK even when every other signal is low.
- With a Redis fake that throws, the service still returns a decision, marked degraded.

**Demo:** a payment in London followed 10 minutes later by one in New York is blocked, and its audit row shows the features and the rule that fired.

## Stage 3: ML and product (v0.5 to v0.9)

### v0.5.0 The ML model joins the rules

**Goal:** a trained model scores every transaction alongside the rules, and every audit row records which model version decided.

**Issues:**

- Dataset: Sparkov (Kaggle’s simulated credit-card transactions, which include customer and merchant locations and timestamps). Load it into Postgres with a script. Drop the name and address columns you don’t need, even though they are synthetic. Add the fraud-label table as `V5`.
- Offline training in Python (or XGBoost4J): a temporal split, training on earlier months and testing on later ones; features computed exactly as the service computes them; class imbalance handled with `scale_pos_weight`; a fixed random seed.
- Report precision, recall and PR-AUC, never accuracy, and choose an operating threshold. Save the model file and a `metrics.json`.
- `XGBoostFraudModel` adapter behind the `FraudModel` port. Combine the scores as section 11 of your original plan says: a hard rule blocks, otherwise the higher of the model score and the soft-rule score.

**Tests first:**

- A feature-order contract: training and serving read the same feature list, so the model never receives columns in the wrong order.
- Train/serve parity: for 50 sample transactions, the features Java computes equal the ones the Python training code computed. This catches the classic skew bug and is a strong interview story.
- The saved model loads and returns a probability between 0 and 1.
- Service specs keep using `FakeFraudModel`, so they stay fast.

**Demo:** `docs/results.md` shows precision, recall and PR-AUC at your threshold on the held-out later months, and an audit row shows the model version.

### v0.6.0 Production basics

**Goal:** you can see what the service is doing, it protects itself, and you have a first measured latency.

**Issues:**

- Metrics on a Prometheus endpoint: a latency histogram, decision counts and rule-hit counts. Structured JSON logs with a request ID.
- `GET /ready` checks that the database is reachable and a model is loaded.
- Per-IP rate limiting in Redis, returning 429.
- Prometheus and Grafana in Compose, with the dashboard saved as JSON in the repo.
- A k6 load test at a fixed request rate; record p50 and p99, then find and fix the first bottleneck.
- Dependabot and JaCoCo coverage in CI.

**Tests first:** readiness turns false when the Postgres container stops; the request after the limit gets 429; the metrics endpoint shows a counter after a scored request.

**Demo:** a Grafana screenshot and the baseline p99 in the README, with the target of under 50 ms from your original plan.

### v0.7.0 Model lifecycle

**Goal:** models are versioned, retrained on new labels, and promoted only when they are better.

**Issues:**

- Model registry table as `V6`, with at most one active model enforced by a unique index.
- The service loads the active model at start-up and reloads it when the active version changes.
- A retrain job: train on labels up to a cutoff, evaluate on the latest period, register the new version, and run the promotion policy. Schedule it with cron in Compose for now, and as a Kubernetes CronJob in v0.10.
- Labels arrive late and from different sources (dataset, chargeback, analyst), as your original schema allows.

**Tests first:** the promotion policy as a `where:` table (don’t promote if recall drops beyond a tolerance, or precision falls below a floor); there is never more than one active model; one integration run of the whole job on a small sample.

**Demo:** run the job twice, list both versions with their metrics, and show audit rows decided by each.

### v0.8.0 Analyst console

**Goal:** a person can review flagged payments and mark them fraud or genuine, and their labels improve the next model.

**Issues:**

- Read and label API: `GET /decisions?decision=CHALLENGE` (paged), `GET /decisions/{id}`, and `POST /decisions/{id}/label`. A label is a new row with source `analyst`; the decision itself is never edited.
- An OpenAPI spec for the API, with TypeScript types generated from it, so the front end and back end cannot drift apart.
- React and TypeScript app (Vite): a review queue, a decision page showing the score, rules fired and feature snapshot, and fraud or genuine buttons.
- Analyst labels feed the v0.7 retrain.

**Tests first:** label API specs (a label is appended; a second label is allowed and the latest wins); component tests with Vitest and React Testing Library; one Playwright end-to-end test that labels a decision and finds the label in the database.

**Demo:** label five decisions in the browser, run the retrain, and see them counted in the new model’s training data.

### v0.9.0 LLM explanations for analysts

**Goal:** each decision gets a short plain-English explanation an analyst can trust, and the LLM never changes a decision.

**Issues:**

- An `ExplanationModel` port with a real LLM adapter and a fake for tests. The input is one audit record: score, decision, rules fired, features and model version. The output is three or four sentences, generated on demand and cached.
- A grounding check: every number and rule name in the explanation must appear in the audit record. If the check fails, the console shows the structured reasons instead.
- Send only the fields the explanation needs; never card numbers or personal details. The API key comes from an environment variable and is never committed.
- An evaluation set of 30 to 50 audit records with reference explanations, scored for faithfulness (no invented numbers), coverage (the main reasons are mentioned) and length. CI runs it against the fake; a manual job runs it against the real model and logs the cost per explanation.

**Tests first:** an explanation quoting 0.93 when the record says 0.91 is rejected; when the LLM times out, the console still shows the structured reasons; the prompt contains no personal fields.

**Demo:** an explanation in the console, plus the evaluation report in `docs/results.md`.

## Stage 4: scale and ship (v0.10 to v1.0)

### v0.10.0 Kubernetes and the cloud

**Goal:** the service runs as several replicas that scale with load, and there is a public demo.

**Issues:**

- A multi-stage Dockerfile with a small JRE base, running as a non-root user. CI builds the image and pushes it to GitHub Container Registry.
- k3d manifests (or a small Helm chart): Deployment, Service, ConfigMap and Secret, liveness on `/health`, readiness on `/ready`, and a HorizontalPodAutoscaler. Postgres and Redis run in the cluster for local use only. The retrain job becomes a CronJob.
- Run the k6 test against the cluster and watch the autoscaler add replicas.
- A Cloud Run demo on GCP’s free tier using a demo profile: in-memory adapters plus a bundled model, so it needs no paid database. Set a £0 budget alert first, and never create Cloud SQL. The demo profile is the ports-and-adapters design paying off.

**Tests first:** a CI step starts the built image and checks `/health`; `kubeconform` validates the manifests in CI.

**Demo:** `kubectl get hpa` showing replicas rising under load, and a public URL that scores a sample transaction.

### v0.11.0 Distributed event path

**Goal:** Sentinel also processes a stream of transactions across several instances, without losing, reordering or duplicating anything for a customer.

**Issues:**

- Kafka (KRaft mode) in Compose and in k3d. Topics `transactions.v1` and `decisions.v1`, partitioned by account ID, so each customer’s events stay in order and go to one consumer.
- Scorer instances in a consumer group. The synchronous `POST /score` path stays for real-time authorisation.
- Idempotent writes: `V7` adds a unique index on the audit table’s transaction reference, so a redelivered transaction is ignored, not scored twice.
- A transactional outbox (`V8`): the decision and its outgoing event are written in one database transaction, and a relay publishes to `decisions.v1`.
- An ADR on at-least-once delivery made safe by idempotency, compared with exactly-once.

**Tests first (Testcontainers Kafka):** the same transaction delivered twice gives one audit row; one account’s events are processed in order; a crash between commit and publish leads to the event being published later, not lost.

**Demo:** replay a slice of the dataset through Kafka with three consumers, kill one partway through, and show that the decision count matches the input count exactly.

### v0.12.0 Resilience and scale

**Goal:** you know how Sentinel behaves when parts fail and where it stops scaling, and you can show the evidence.

**Issues:**

- Shard the Redis keys across a Redis Cluster, and write an ADR on what happens when Redis is down: fall back to rules only with stricter thresholds, rather than letting everything through or blocking everyone.
- Chaos tests with Toxiproxy (it has a Testcontainers module): add latency to Redis and Postgres, then cut them off. In k3d, kill a scorer pod under load.
- Backpressure: bounded queues and consumer batch sizes, and a fast 503 when overloaded instead of slow timeouts.
- A scaling test at 1, 2 and 4 replicas. Find the bottleneck (often the audit inserts) and fix it, for example with batched inserts or a monthly partitioned audit table.

**Tests first:** under Toxiproxy faults, no decision is lost or duplicated and degraded decisions are marked as such; the time for p99 to recover after a fault is measured and recorded.

**Demo:** a throughput and p99 chart for 1, 2 and 4 replicas, and a short write-up of each chaos experiment in `docs/results.md`.

### v1.0.0 Write-up and polish

**Goal:** someone who opens the repo for two minutes understands the problem, the design and the evidence.

**Issues:**

- A README written like an engineering blog post: the problem, the architecture diagram, the main decisions (linking the ADRs), the results (latency, PR-AUC, scaling, chaos findings) and what you would do next. Cite the real-world references, such as Sherlock’s under-50 ms scoring.
- Architecture diagrams at two levels: the system in context, then its containers (service, Postgres, Redis, Kafka, console, retrain job).
- A 2-minute demo video or GIF.
- Close or label the remaining issues, pin the repo on your GitHub profile, and tag v1.0.0.

### After v1.0

Pick these up only once v1.0 is polished:

- Train CatBoost, as Sherlock does, and compare it with XGBoost on the same split.
- Shadow deployment: run a candidate model alongside the active one and compare their decisions before promoting it.
- An unsupervised anomaly score for cold-start customers with no history.
