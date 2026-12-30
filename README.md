# charge-hub

charge-hub is a driver-side EV charging platform (eMSP) built with Spring Boot and Spring Modulith.
Drivers can find chargers, see prices, start and stop charging sessions, and get receipts.
**Operators, prices and sessions are simulated**: no real operator networks or payments are involved.

**Status:** Work in progress; v1.0 planned for May 2027.

## Domain terms

| Term | Meaning |
|------|---------|
| Operator (CPO) | Charge point operator: the company that runs the charging stations. |
| eMSP | E-mobility service provider: the driver-facing side, working across many operators. charge-hub is an eMSP, not an operator. |
| Location | A site where an operator has chargers. |
| EVSE | Electric Vehicle Supply Equipment: one charging point, charging one car at a time. |
| EVSE ID | `<CC>*<OperatorID>*E<id>`, for example `DE*ABC*E0001` (country, operator, charging point). |
| Tariff | The price of charging: per kWh, per minute and per session, before VAT. |
| OCPI | Open Charge Point Interface: the protocol CPOs and eMSPs use to exchange data. |

## Requirements

- JDK 25
- No local Maven install needed: the Maven Wrapper (`mvnw` / `mvnw.cmd`) is included.

## Layout

```
pom.xml            parent pom (Spring Boot parent, version properties, Spring Modulith BOM)
apps/platform/     charge-hub-platform: the Spring Boot application
```

## Build

```bash
./mvnw verify          # macOS / Linux / Git Bash
.\mvnw.cmd verify      # Windows PowerShell
```

## Development setup

Java code is formatted with [Spotless](https://github.com/diffplug/spotless) (Palantir Java Format);
`./mvnw verify` fails on unformatted code. Enable the pre-commit hook once per clone; it formats
staged Java files before each commit:

```bash
git config core.hooksPath .githooks
./mvnw spotless:apply  # format everything by hand
```

## Run

```bash
./mvnw -pl apps/platform spring-boot:run
# or, after a build:
java -jar apps/platform/target/charge-hub-platform-0.0.1-SNAPSHOT.jar
```

Then check health at http://localhost:8080/actuator/health.

```bash
# run mcp-server inspector
npx @modelcontextprotocol/inspector java -jar apps/mcp-server/target/charge-hub-mcp.jar
```

## License

Copyright 2026 VietSherlock. Licensed under the [Apache License 2.0](LICENSE).
