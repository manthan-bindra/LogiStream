# LogiStream test plan and execution record

## Automated demo-mode smoke test

The dependency-free workflow harness is `src/test/java/com/logistream/LogiStreamWorkflowTest.java`; Maven invokes it through `LogiStreamIntegrationTest` when no MySQL server is reachable.

Executed in the build environment with `javac --release 17` and `java`:

- Invalid OTP rejected.
- OTP-verified delivery changes status to `DELIVERED`.
- Receiver name and delivery confirmation record retained in repository.
- Delivery tracking event recorded.
- Expired OTP rejected.
- Failed attempt recorded and future reschedule enforced.
- Second and third attempts recorded; fourth attempt rejected.
- Return remains in progress until reverse route completion.
- Reverse checkpoints retained.
- Overdue checkpoint creates delay alert and customer notification.
- Later checkpoint ETA recalculated.
- Shipment CSV generated and read back.
- Concurrent demo shipment writes complete.
- Fixed five-stop simulated route advances and records checkpoint arrivals.
- Destination arrival waits for OTP verification; OTP then completes delivery.
- Tracking scheduler and background report executor shut down.

**Result in this environment: 34 assertions passed.** This is a demo-mode test, not a MySQL persistence test. A separate scripted console session also exercised customer registration/login/booking/history/tracking, admin analytics/reports/fleet/route views, and delivery dispatch/OTP confirmation. It uses no real SMS gateway and no live GPS feed.

## Environment verification

| Check | Result |
|---|---|
| JDK | Java 26 runtime; main sources compiled successfully with `javac --release 17` |
| Maven | CLI not installed; Maven commands are unavailable in this environment |
| MySQL client/server | MySQL 9.7.1 reachable; isolated `logistream_final_db` initialized from the project schema and migration |
| Main Java sources | Compiled successfully using `javac --release 17` |
| Demo workflow harness | 34 assertions passed |
| JDBC application startup | Confirmed; app reports MySQL mode using the local `.env` |
| Live MySQL CRUD/restart persistence | Not yet exercised end to end |

## Manual MySQL integration checklist

Run these tests on the machine where MySQL is installed and `LOGISTREAM_DB_*` is configured. Record actual results before claiming a pass.

1. Execute `database/schema.sql`; it creates a fresh `logistream_final_db` database.
2. Start the app and confirm the console reports MySQL connected.
3. Register a customer and log in with that account.
4. Book a shipment; verify the row in `shipments`, assigned warehouse/vehicle, invoice file and initial `tracking_events` row.
5. Dispatch the shipment in the delivery portal; verify `delivery_assignments` and `shipment_checkpoints` rows.
6. Wait for the scheduled route; verify actual arrival/departure timestamps and tracking events in MySQL.
7. Track the shipment in the customer portal; verify completed/current/upcoming checkpoint display and notifications.
8. Generate an OTP; inspect that only the hash is stored in `delivery_otps`. Try a wrong OTP, wait for expiry for a separate test OTP, then try the correct OTP.
9. Confirm delivery; verify `delivery_confirmations`, shipment status and tracking event. Try to reuse the OTP.
10. On another shipment, record failure attempt 1 with a future retry. Confirm dispatch is rejected before its scheduled time and accepted after the time.
11. Record attempts 2 and 3. Confirm attempt 4 and rescheduling after attempt 3 are rejected.
12. Initiate a return on a failed shipment. Record each reverse checkpoint arrival/departure. Confirm `shipments.status` becomes `RETURNED` only at completion and `return_checkpoints`/`return_requests` persist.
13. Create an overdue checkpoint for a test shipment; verify `delay_alerts`, shifted future `estimated_arrival` values, tracking history and `customer_notifications`.
14. Use Admin Portal analytics and export shipment, delivery and customer CSV files plus audit log.
15. Stop the application, restart it, log in again and confirm shipment, tracking, delivery, attempt, return, notification and delay records remain available.
16. Dispatch multiple test shipments close together and verify each tracking job progresses without corrupting shared records.
17. Exit normally and confirm scheduled/background threads terminate.

## Resetting test data

Use a disposable database for integration testing. Do not delete production rows. The schema has foreign keys and should be reset in dependency order if a clean test is required.
