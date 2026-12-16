# LogiStream – Logistics and Delivery Management System

LogiStream is a console-only academic logistics application built with Java 17, Maven, MySQL and JDBC. It retains the existing customer, admin and delivery-agent portals and their service/repository architecture. No GUI, web framework, ORM or external routing/GPS service is used.

## Team module ownership

- **Vanshika – Customer Portal:** registration/login, booking, pricing, vehicle recommendation, booking history, shipment tracking and customer notifications.
- **Manthan – Admin Portal:** shipment visibility, warehouse capacity, fleet/vehicle visibility, analytics, delay history and file reports.
- **Shreya – Delivery Agent Portal:** dispatch, simulated checkpoint updates, delivery scheduling, OTP proof of delivery, failed attempts, rescheduling and returns.

The portals share the same shipment model and MySQL database. Shared database/repository/service code stays in the existing `com.logistream` package structure; the team split is documented in `docs/PROJECT_ARCHITECTURE.md`.

## Requirements

- JDK 17 or newer
- Maven 3.8+
- MySQL 8+
- VS Code with Java Extension Pack (or another Java IDE)

## Setup

1. Extract `LogiStream_Final.zip` and open the extracted project folder in VS Code.
2. Create/configure a MySQL account for the project. Do not commit credentials.
3. For a new database, execute `database/schema.sql` in MySQL Workbench. It creates `logistream_final_db`, the original application tables, the delivery-operation tables and sample vehicle/warehouse rows.
4. For an existing database whose core tables already match this project, execute `database/migrations/001_delivery_tracking_upgrade.sql` after selecting `logistream_final_db`. If shipment, vehicle, or warehouse columns differ, create a fresh database with `database/schema.sql`; the migration does not convert older core tables.
5. Optionally run `database/sample_data.sql` to add the idempotent sample fleet/warehouse rows to an existing database.
6. Copy `.env.example` to `.env` and enter your own local values, or set these environment variables:
   - `LOGISTREAM_DB_URL` (default URL is `jdbc:mysql://localhost:3306/logistream_final_db?useSSL=false&serverTimezone=UTC`)
   - `LOGISTREAM_DB_USER`
   - `LOGISTREAM_DB_PASSWORD`
7. From the project root:

   ```bash
   mvn clean test
   mvn exec:java
   ```

No database username/password is embedded in Java source. If MySQL is not reachable, the app starts in demo/in-memory mode; demo data is temporary and does not survive restart. Database mode is required to verify persistence across application restarts.

## Portal walkthrough

### Customer Portal

- Register, then log in.
- Book a shipment, select a recommended vehicle and review the estimated price.
- Open booking history or track a shipment belonging to the logged-in customer.
- Tracking displays event history, planned checkpoints, current/completed/upcoming stops, expected/actual arrival and departure, and customer notifications.

### Admin Portal

- View shipments and available warehouses.
- Review total, delivered, pending, failed and returned shipment counts.
- Review delay alerts, average vehicle capacity utilization and warehouse slot usage.
- Export shipment, delivery and customer CSV files, or export the audit log. Shipment CSV can be read back using `ReportService.readCsv`.
- Queue a shipment CSV export on the background report executor.

### Delivery Agent Portal

- Dispatch a confirmed shipment and start simulated checkpoint updates.
- Update in-transit progress manually.
- Generate a six-digit delivery OTP. The console displays it as a **simulated SMS**; no real SMS gateway is connected. OTPs expire after ten minutes and are stored as SHA-256 hashes in MySQL.
- Confirm delivery only after OTP verification; receiver name, timestamp and remarks are saved.
- Record failed attempts and optional future rescheduling. A retry cannot be dispatched before its scheduled time. A maximum of three attempts is enforced; the third attempt cannot be rescheduled.
- Initiate a return after a failed delivery, then record each reverse-route checkpoint arrival and departure. The shipment becomes `RETURNED` only after the return reaches the pickup/origin checkpoint and its final checkpoint operation is recorded.

## Tracking and delay behavior

The primary simulated route is **Chandigarh → Ambala → Karnal → Panipat → Delhi**. The reverse route is used by return processing. Other pickup/delivery city pairs are represented by their endpoints only. Checkpoint progression is scheduled in five-second demo intervals by default. This is a deterministic academic simulation, **not GPS, live vehicle telemetry or a carrier feed**.

The delay monitor compares planned checkpoint arrival times with actual arrivals. Overdue or late checkpoints create a persistent delay alert, shift the estimated times of later planned checkpoints and create a customer notification. The revised final checkpoint ETA is recorded with the delay alert.

## Reports and generated files

- Invoice text files: `invoices/`
- CSV and audit reports: `reports/`
- Application audit log: `logs/logistream.log`

These are local files. MySQL stores shipment, tracking, delivery, failed-attempt, return, notification and delay records when database mode is active.

## Tests and verification

`src/test/java/com/logistream/LogiStreamWorkflowTest.java` is a dependency-free demo-mode workflow harness. Maven's JUnit wrapper runs it when MySQL is unavailable; it skips when a live MySQL connection is available so it cannot accidentally write test data to a user's database.

Run:

```bash
mvn clean test
```

The smoke test covers OTP rejection, expiry and reuse, OTP delivery confirmation, attempt limits, third-attempt reschedule restriction, scheduled retry restrictions, ordered reverse return completion, delay alerts/ETA recalculation, CSV write/read, concurrent in-memory shipment writes, and scheduler/background executor shutdown. A scripted demo-mode console session also exercised the customer, admin and delivery-agent portals end to end. This does not replace the manual MySQL integration checklist in `docs/TESTING.md`.

## Known academic limitations

- OTP delivery is simulated in the console; no SMS/email gateway is configured.
- Route progress is simulated, not GPS.
- Demo/in-memory mode does not persist between runs.
- Admin and delivery-agent portal menus are open for academic demonstration; role-based admin/agent authentication is not implemented.
- Rescheduling is stored and enforced against early dispatch; the agent manually dispatches the retry after the scheduled time.
- Vehicle utilization is a shipment-weight/capacity estimate, not real-time telematics.
- MySQL schema/migration execution and restart persistence must be tested against the student's local MySQL server.

See `docs/PROJECT_ARCHITECTURE.md`, `docs/JAVA_SYLLABUS_MAPPING.md`, `docs/TESTING.md` and `docs/UPGRADE_NOTES.md` for implementation details.
