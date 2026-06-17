# EmployeeProject

This README documents how the `EmployeeProject` Spring Boot application was created, how to build/run it, how to test the REST endpoints (POST/GET) and how the date fields are handled.

---

## Project summary

- A small Spring Boot application exposing REST endpoints to create and retrieve `Employee` entities stored in PostgreSQL.
- Key features:
  - `Employee` is a JPA entity (table name `employee`).
  - `dateOfJoining` and `dateOfBirth` fields are `java.time.Instant` and should be sent/received as ISO-8601 instants in JSON.
  - Uses Spring Data JPA (`EmployeeRepository`) and a simple `EmployeeService` and `EmployeeController`.

---

## Important project files

- `pom.xml` — Maven configuration and dependencies (Spring Boot parent, web, data-jpa, devtools, lombok, postgresql runtime scope).
- `src/main/java/com/spring_boot_practice/EmployeeProject/EmployeeProjectApplication.java` — main class.
- `src/main/java/com/spring_boot_practice/EmployeeProject/Models/Employee.java` — Entity class annotated with `@Entity` and `@Table(name = "employee")`.
- `src/main/java/com/spring_boot_practice/EmployeeProject/Repository/EmployeeRepository.java` — extends `JpaRepository<Employee, Long>`.
- `src/main/java/com/spring_boot_practice/EmployeeProject/Services/EmployeeService.java` — service layer to save and fetch employees.
- `src/main/java/com/spring_boot_practice/EmployeeProject/Controller/EmployeeController.java` — REST controller exposing POST `/add` and GET `/{id}`.
- `src/main/resources/application.properties` — database and JPA configuration.

---

## Prerequisites

- Java 17+ (project `pom.xml` sets `java.version` 17; logs show Java 20 was used when run). Use a modern JDK.
- Maven 3.6+
- PostgreSQL running and accessible with the credentials in `application.properties` (or update the file to match your DB).

---

## Database configuration (example)

The project uses `src/main/resources/application.properties`. Example values used in this project:

```ini
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=<your-db-password>
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

- `spring.jpa.hibernate.ddl-auto=update` is set for development so Hibernate will create/update the `employee` table automatically. For production, use controlled migrations (Flyway/Liquibase) and do not use `update`.

---

## Build

From the project root run:

```powershell
mvn -DskipTests clean package
```

This will create an executable jar in `target/EmployeeProject-0.0.1-SNAPSHOT.jar`.

---

## Run

Run the jar (default port 8080):

```powershell
java -jar "target\EmployeeProject-0.0.1-SNAPSHOT.jar"
```

Run on different port (example 8081):

```powershell
java -jar "target\EmployeeProject-0.0.1-SNAPSHOT.jar" --server.port=8081
```

Or run with Maven (development):

```powershell
mvn spring-boot:run -Dspring-boot.run.fork=false
```

Notes:
- If you see "Port 8080 was already in use" then either stop the process using that port or run the jar on another port (see above).

---

## REST endpoints

Controller: `EmployeeController` (file: `src/main/java/.../Controller/EmployeeController.java`)

- POST `/add` — create an employee
  - Request body: JSON representation of `Employee` (do NOT include `id`, it is generated)
  - Returns: the saved `Employee` with generated `id`

- GET `/{id}` — get an employee by id
  - Example: `GET http://localhost:8080/1`

Example endpoint URLs (default port):
- POST: `http://localhost:8080/add`
- GET: `http://localhost:8080/{id}`

---

## JSON body example (use ISO-8601 Instants for Instant fields)

The `Employee` entity uses `java.time.Instant` for `dateOfJoining` and `dateOfBirth`. Jackson will deserialize ISO-8601 strings such as `2024-06-23T18:30:00Z` into `Instant`.

Example JSON (Asia/Kolkata midnight interpretation of the dates `24/6/2024` and `24/6/2003`):

```json
{
  "firstName": "Shweta",
  "lastName": "Kumar",
  "salary": 50000.0,
  "dateOfJoining": "2024-06-23T18:30:00Z",
  "email": "shweta@example.com",
  "designation": "Developer",
  "dateOfBirth": "2003-06-23T18:30:00Z"
}
```

If you prefer to interpret the dates as UTC-midnight, use these instants instead:

```json
{
  "dateOfJoining": "2024-06-24T00:00:00Z",
  "dateOfBirth": "2003-06-24T00:00:00Z"
}
```

Quick curl example (Windows cmd; prefer using a body file to avoid quoting issues):

1) Create `body.json` with the JSON above (use Notepad or echo carefully).

2) Run:

```cmd
curl -X POST "http://localhost:8080/add" -H "Content-Type: application/json" --data-binary "@body.json"
```

PowerShell alternative:

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/add" -ContentType "application/json" -Body (Get-Content .\body.json -Raw)
```

---

## Date conversion (d/M/yyyy -> Instant)

If you start with date strings like `24/6/2024` and `24/6/2003`, parse them in Java and convert to `Instant` like this:

```java
import java.time.*;
import java.time.format.DateTimeFormatter;

DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d/M/yyyy");
ZoneId kolkata = ZoneId.of("Asia/Kolkata");

Instant doj = LocalDate.parse("24/6/2024", fmt).atStartOfDay(kolkata).toInstant();
Instant dob = LocalDate.parse("24/6/2003", fmt).atStartOfDay(kolkata).toInstant();

// Values you'll send in JSON (Asia/Kolkata -> Instant):
// doj = 2024-06-23T18:30:00Z
// dob = 2003-06-23T18:30:00Z
```

Or for UTC-midnight interpretation:

```java
Instant dojUtc = Instant.parse("2024-06-24T00:00:00Z");
Instant dobUtc = Instant.parse("2003-06-24T00:00:00Z");
```

---

## How to verify table and data in PostgreSQL

Open `psql` or any DB client and connect to the same database defined in `application.properties`.

Using `psql`:

```bash
psql -U postgres -d postgres
# at psql prompt
\dt            -- list tables
\d employee    -- describe the employee table
SELECT * FROM employee LIMIT 10;
```

If no `employee` table exists:
- Confirm the application started successfully and logged that Hibernate initialized the EntityManagerFactory and Hikari added a connection.
- Confirm `spring.jpa.hibernate.ddl-auto=update` in `application.properties` while developing.
- Confirm the app connected to the same database you inspected (same host, port, database name and user).

---

## Troubleshooting common issues

- "Cannot load driver class: org.postgresql.Driver"
  - Ensure `org.postgresql:postgresql` is present in `pom.xml`. It is configured with `<scope>runtime</scope>` in this project.
  - Rebuild with Maven: `mvn -U -DskipTests clean package` and run the jar.

- "Port 8080 was already in use"
  - Find the process using port 8080 (Windows):
    ```cmd
    netstat -aon | findstr ":8080"
    tasklist /FI "PID eq <pid>"
    taskkill /PID <pid> /F
    ```
  - Or run the app on another port:
    ```powershell
    java -jar "target\EmployeeProject-0.0.1-SNAPSHOT.jar" --server.port=8081
    ```

- Jackson date parse errors when POSTing the non-ISO format (like `24/6/2024`)
  - Provide date fields as ISO-8601 Instants (example above), or add a custom Jackson deserializer to accept `d/M/yyyy` strings.

---

## Suggested next improvements

- Use DTOs for request bodies instead of using the JPA entity directly.
- Add validation (`@Valid`, `@NotNull`, `@Email`, etc.) for request payloads.
- Return proper HTTP status codes (201 Created for POST, 404 for not found) using `ResponseEntity`.
- Use migration tool (Flyway or Liquibase) for schema changes in production.
- Secure DB credentials with environment variables or Spring Boot `application-{profile}.properties` and do not commit secrets.

---

## Contact / notes

This README was generated to document what you have in the repository and the commands to build, run and test. If you'd like, I can:

- Add example `body.json` to the repo and run a test POST and show the saved row, or
- Change the controller to RESTful base path `/employees` and return `ResponseEntity`, or
- Add a small DTO and a Jackson deserializer so you can POST `24/6/2024` directly.

Tell me which option you'd like next.

