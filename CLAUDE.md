# charge-hub

Driver-side EV charging platform (an eMSP, like Octopus Electroverse): drivers find chargers,
see an honest cost estimate for their car, start and stop sessions, and get receipts.
A separate `cpo-simulator` (later) plays three made-up charge point operators over OCPI 2.2.1.

This is a personal portfolio and learning project. Operators, prices, sessions and drivers
are simulated. Charger locations will later come from the Bundesnetzagentur register (CC BY 4.0).

## Stack

- Java 25, Spring Boot 4.2 (Spring Framework 7.1), Maven multi-module with the Maven Wrapper
- Spring Modulith 2.2 (modular monolith; events between modules)
- Spring MVC on virtual threads, Jackson 3
- Spring AI 2.1 (MCP server starter, only in `apps/mcp-server`)
- Coming later, do not add yet: PostgreSQL/PostGIS, Flyway, JPA, Keycloak, Kafka

## Layout

```
pom.xml                 parent pom: Boot parent, version properties, BOMs
apps/platform/          charge-hub-platform, the Spring Boot application
apps/mcp-server/        charge-hub-mcp-server, a separate Spring Boot MCP server (stdio)
api/                    (later) openapi.yaml, the source of truth for the driver API
docs/adr/               (later) architecture decision records
```

Base package: `io.github.vietsherlock.chargehub.platform`.
Each Spring Modulith module is a direct subpackage (catalog, pricing, sessions, billing, ...).
Code in a module's subpackages is internal; other modules use only its top-level package
or listen to its events.

## Commands

Run from the repo root.

- Build and all tests: `./mvnw verify` (Windows PowerShell: `.\mvnw.cmd verify`)
- One module: `./mvnw -pl apps/platform verify`
- Format code: `./mvnw spotless:apply`
- Run the app: `./mvnw -pl apps/platform spring-boot:run`
- Health check: http://localhost:8080/actuator/health

## Conventions

- **Records** for DTOs, value objects, events and configuration properties.
- **Errors** are Problem Details (RFC 9457) with an error code and field errors,
  produced in one `@RestControllerAdvice`. Never return stack traces.
- **Money** is `BigDecimal` with a currency, never `double`. Round each line to cents with
  `RoundingMode.HALF_UP`. In JSON, money is `{"amount":"12.34","currency":"EUR"}`.
  Prices are stored before VAT, together with the VAT rate.
- **Contract-first API** (from the REST weeks, Feb 2027; `api/openapi.yaml` and
  OpenAPI Generator don't exist yet)**:** change `api/openapi.yaml` first, then generate the interfaces
  (OpenAPI Generator, `interfaceOnly`) and implement them. Never hand-write an endpoint
  that is not in the spec.
- **Time:** `Instant` in UTC; ISO-8601 in JSON.
- **Injection:** constructor injection only; no field `@Autowired`.
- **Module boundaries:** no direct calls into another module's internal packages.
  The `ModularityTests` test (`ApplicationModules.of(PlatformApplication.class).verify()`)
  must stay green.
- **Tests:** JUnit 6 (Jupiter, version managed by Spring Boot) and AssertJ. Pricing and state rules get plain unit tests;
  web layer gets slice tests. Every bug fix gets a test that failed before the fix.
- **EVSE IDs** follow the EU format `<CC>*<OperatorID>*E<id>`, for example `DE*VLT*E0001`.
- **Operators are made up.** Never use real operator names, real prices or real people.

## Never

- Never use client or employer code, data, names or internal documents. Everything here
  is written from scratch.
- Never commit secrets. Configuration secrets come from environment variables;
  `.env` is git-ignored.
- Never add a dependency, plugin or new module without asking first.
- Never change `LICENSE`.

## AI workflow

- For any change touching more than one file, start in plan mode and show the plan
  before editing.
- Keep changes small: one concern per change.
- Run `./mvnw verify` before saying a task is done, and show the result.
  If it fails, say so; do not hide or skip tests.
- Show the diff and wait for my approval before committing.
- After each finished task, add one line to `AI-LOG.md`: date, task, what you changed,
  what I corrected.
- If a version, API or behaviour is uncertain, check the official docs instead of guessing,
  and say which source you used.
- Ask when a requirement is unclear instead of inventing business rules.
