# ColdChain 360 — Integrated application package

This package extends the supplied Spring Boot/MySQL project with a React operations console, stock transaction APIs, order reservation/dispatch, manual temperature records, stock movement history, configurable CORS, public registration with first-user administrator setup, and optional environment-driven administrator bootstrap.

## Included modules

- Authentication: JWT login, BCrypt password hashes, optional environment-driven admin bootstrap.
- Master data: products, suppliers, warehouses and batches (existing APIs).
- Inventory: inventory records and receive/reserve/release/dispatch/transfer operations.
- Order workflow: create order (reserves stock), dispatch reserved order, cancel reserved order (releases stock).
- Cold-chain records: manual warehouse temperature entries with configurable acceptable range and out-of-range list.
- Audit trail: stock movement records for receive/reserve/release/dispatch/transfer.
- React web console: dashboard, master data, inventory operations, orders, temperature logs and movement history.
- Docker Compose: MySQL, backend and frontend containers.

## Requirements

- Local: JDK 21 recommended (project uses Java 17 bytecode target), Maven 3.9+, Node.js 20+ and MySQL 8.
- Container: Docker Desktop with Compose.

## Run locally on Windows (CMD)

1. Create the database in MySQL Workbench:

   ```sql
   CREATE DATABASE coldchain360_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Generate a JWT key from CMD:

   ```cmd
   cd tools
   javac GenerateJwtSecret.java
   java GenerateJwtSecret
   ```

   Copy the generated Base64 string privately. It is not a password and must not be committed.

3. Start backend from a CMD terminal:

   ```cmd
   cd coldchain360
   run-local.cmd
   ```

   Enter your MySQL password and the generated JWT key when prompted. No admin account is required at startup: the first person to register in a fresh database becomes the administrator; later registrations receive standard user access.

4. In a second CMD terminal:

   ```cmd
   cd frontend
   npm install
   npm run dev
   ```

5. Open http://localhost:5173. The registration page appears first. Create the first account; it receives the administrator role and is signed in automatically. Existing users can choose the Login link.

The backend runs at http://localhost:8080. Health check: http://localhost:8080/api/health.

## Run with Docker Compose

1. Copy `.env.example` to `.env`.
2. Replace every placeholder with unique secrets. `JWT_SECRET` must be Base64 encoding of at least 32 random bytes. You can generate it using the Java utility above.
3. Start:

   ```bash
   docker compose up --build -d
   ```

4. Open http://localhost:3000.
5. Stop with `docker compose down`. Persistent MySQL data remains in the `coldchain_data` volume. To delete all database data, `docker compose down -v` (destructive).

## API summary

- `POST /api/auth/register` (first registered user becomes administrator; later users are standard users)
- `POST /api/auth/login`
- `GET|POST|DELETE /api/products`
- `GET|POST|DELETE /api/suppliers`
- `GET|POST|DELETE /api/warehouses`
- `GET|POST|DELETE /api/batches`
- `GET|POST|DELETE /api/inventory`
- `POST /api/operations/receive`
- `POST /api/operations/reserve`
- `POST /api/operations/release`
- `POST /api/operations/dispatch`
- `POST /api/operations/transfer`
- `GET /api/operations/movements`
- `POST /api/operations/temperature`
- `GET /api/operations/temperatures`
- `GET /api/operations/temperature-alerts`
- `GET|POST /api/orders`
- `POST /api/orders/{id}/dispatch`
- `POST /api/orders/{id}/cancel`

All API endpoints except login and health require `Authorization: Bearer <JWT>`.

## Important production deployment checklist

This is an integrated application build, not a certified production release. Before exposing it to real customers or live inventory:

1. Add and review Flyway/Liquibase migrations; the included local/Compose profile currently uses Hibernate `ddl-auto=update` for first-run convenience. Production should use `validate` after reviewed migrations exist.
2. Put the frontend behind HTTPS using a managed reverse proxy/load balancer and set `CORS_ALLOWED_ORIGINS` to the exact public frontend origin.
3. Use a managed/private MySQL service, least-privilege DB user, encrypted backups and a tested restore procedure.
4. Store secrets in a secrets manager; rotate any credentials that were previously included in project archives.
5. Add automated integration tests against MySQL, authorization/role policies for every operation, rate limiting, structured audit actor identity, monitoring and alert delivery.
6. Connect actual temperature sensors/gateways if continuous monitoring is required. The current temperature feature records manual readings; it is not an IoT integration.
7. Review order/customer requirements, retention, privacy, concurrency, idempotency and stock reconciliation with real operational users.
8. Run dependency/security scanning and load testing before production sign-off.

The app has not been compiled or executed in this packaging environment because Maven/npm dependency downloads were unavailable. Run the build and acceptance tests on your machine before relying on it. Do not treat a successful container build alone as a production certification.
