# charge-hub

charge-hub is a Spring Boot / Spring Modulith application for managing EV charging. It brings
charge-point operators, pricing and charging sessions together behind one platform API.
**Operators, prices and sessions are simulated**: no real operator networks or payments are involved.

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

## Run

```bash
./mvnw -pl apps/platform spring-boot:run
# or, after a build:
java -jar apps/platform/target/charge-hub-platform-0.0.1-SNAPSHOT.jar
```

Then check health at http://localhost:8080/actuator/health.
