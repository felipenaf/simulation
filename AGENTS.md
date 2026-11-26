# Simulation

## What this project is
Spring Boot REST API for customer records and credit/financial simulations (Brazilian domain: CPF, CEP, Brazilian states). Supports customer CRUD, paginated listings, per-customer loan simulations, and export to JSON/CSV/TXT via a factory pattern. Full details: `README.md`.

## Stack and setup
- Java 21, Spring Boot 3.5.16, Maven (use bundled `./mvnw`), PostgreSQL 18 via Docker Compose.
- Dependencies: Spring Web, Data JPA, Validation, PostgreSQL driver, Jackson CSV, Lombok, spring-boot-starter-test.
- No formatter/linter/CI config is defined; project uses IntelliJ settings in `.idea/` (UTF-8, Lombok annotation processing).

## Commands
- Start DB: `docker compose up -d` (database `simulation`, user/pass `postgres`/`postgres`, host port **5433**).
- Run: `./mvnw spring-boot:run` → `http://localhost:8080`.
- Test: `./mvnw clean test`. Build: `./mvnw package`.
- `@SpringBootTest` (`contextLoads`) requires the database; other tests are pure MockMvc/Mockito/Bean Validation.

## Configuration
- `src/main/resources/application.properties` hardcodes JDBC URL `localhost:5433/simulation`, credentials, `ddl-auto=update`, `show-sql=true`. No profiles or env-var overrides.
- `src/main/resources/messages.properties` holds log message keys used via `MessageHelper`.

## Layout (all under `src/main/java/com/example/simulation/`)
- `SimulationApplication.java` — Spring Boot entrypoint.
- `controller/` — `CustomerController`, `SimulationController`: REST endpoints and HTTP status mapping.
- `service/` — `CustomerService`/`Impl`, `SimulationService`/`Impl`, `SimulationExporter` + `Csv`/`Txt` + `Factory`, `MessageHelper`, `SimulationInstallmentAmount`.
- `repository/` — Spring Data JPA `CustomerRepository`, `SimulationRepository`.
- `entity/` — `Customer`, `Address`, `Simulation`, `State` (enum of Brazilian states).
- `dto/` — Java records for requests/responses, `PageResponse<T>`, `ErrorResponse`.
- `validation/` — `@ValidCPF`, `CpfConstraintValidator`, `CpfValidator`.
- `exception/` — `GlobalExceptionHandler` (`@RestControllerAdvice`) and domain `RuntimeException`s.
- `enums/ExportFormat.java` — `JSON`, `CSV`, `TXT`.
- `src/test/java/...` mirrors the production packages.

## Architecture and conventions
- Flow: `controller → service interface + Impl → JpaRepository → entity`; DTOs isolate the API from persistence, with static `from(...)` mappers.
- Constructor injection only; `@Transactional` on mutating service methods; `Simulation.dateTime` set in `@PrePersist`.
- Customer rules: unique CPF, PATCH is partial vs PUT full replacement, customers with simulations cannot be deleted.
- Simulations: 1–5 per POST; listing paginated and filterable by `format` (`JSON`/`CSV`/`TXT`). Exporters are Spring beans keyed by `format()` and resolved by `SimulationExporterFactory`.
- Pagination: `page` is 1-based, `quantity_per_page` defaults to 10, max 100.
- Errors: bean/method validation and bad JSON → 400; domain conflicts (`CustomerNotFoundException`, duplicates, linked simulations) are caught in controllers → 404/409; otherwise 500 with `ErrorResponse`.
- DTOs are records; compact constructors sanitize CPF/CEP/whitespace. Lombok `@Builder`, `@Getter`, `@Setter`, `@Slf4j` on entities/services/controllers.
- Naming/comments and test names are largely in Portuguese; recent work is translating production logs/identifiers to English. Match the style of the file you edit.

## Known gaps / beware before changing
- `SimulationServiceImpl.calculateInstallment(...)` is a stub returning `null`; do not assume real installment math exists.
- `@ValidCPF` exists but is not yet applied to DTO fields; CPF is only checked with `@Size`/`@NotBlank` plus normalization.
- `CustomerServiceImpl.calculateCustomerNamesForCityAndState(...)` has a TODO to move logic into the repository.
- `SimulationExporterTxt` delegates to the CSV exporter; CSV uses `;` separators via Jackson CSV.
- `target/` is build output and `.idea/` is IDE state — do not edit. An empty stray `https:/repo.maven.apache.org/maven2` directory exists at the repo root (artifact of a bad download command).
- Tests assert exact Bean Validation messages (default English text, e.g. `must not be blank`); changing DTO validation messages requires updating corresponding tests.
