# LogiStream upgrade notes

## Existing project preserved

The existing Java/Maven package layout, console entry point, customer/admin/delivery portals, customer registration, booking/pricing, vehicle recommendation, warehouse allocation, shipment repository, tracking event repository, invoice writer and checkpoint simulator have been retained and extended.

## Added / completed workflows

- Secure six-digit OTP generation using `SecureRandom`; OTPs expire after ten minutes, are stored as SHA-256 hashes in MySQL, and are atomically marked used during verification.
- OTP-gated delivery confirmation with receiver name, timestamp and remarks. The simulator no longer marks a shipment delivered by itself.
- Failed delivery attempt history, reasons, future reschedule timestamp, customer notifications and three-attempt enforcement.
- Reschedule-time enforcement: a retry in `CONFIRMED` status cannot be dispatched before its saved due time.
- Return request persistence and reverse route checkpoints with actual arrival/departure timestamps. A shipment becomes `RETURNED` only after the final origin checkpoint is completed.
- Scheduled delay monitoring, persistent alerts, revised future checkpoint ETAs and customer notifications.
- Admin shipment analytics, vehicle capacity utilization estimate and warehouse capacity view.
- Shipment, delivery and customer CSV reports; CSV readback; audit log export; background shipment report execution.
- JDBC persistence repositories for delivery confirmation, OTP, attempts, return records, notifications and delay history.
- Database migration `database/migrations/001_delivery_tracking_upgrade.sql` and full fresh-install schema.
- Demo-mode smoke tests and documentation for concepts intentionally not used.

## Important limits

- Console OTP output is a simulated SMS, not a real SMS gateway.
- Tracking is a fixed scheduled simulation, not GPS/telematics. The main Chandigarh–Delhi route is Chandigarh → Ambala → Karnal → Panipat → Delhi; other city pairs use endpoints only.
- Rescheduling is persisted and enforced, but an agent manually dispatches the retry after its scheduled time.
- Admin and delivery-agent authentication remains open for academic demonstration.
- Demo/in-memory mode is intentionally temporary; MySQL is required for restart persistence.
- A few syllabus topics (for example `StringBuffer`, 2D arrays, `wait/notify`, binary file streams and wildcard generics) have no meaningful need in the current domain and are documented as not used in `JAVA_SYLLABUS_MAPPING.md`.

## Verification record

Main Java sources compiled with `javac --release 17` and the demo workflow harness passed all 34 assertions. MySQL 9.7.1 is reachable; the isolated `logistream_final_db` schema and migration were applied, and application startup confirmed JDBC mode. Maven CLI is not installed. Full live MySQL CRUD and restart persistence still need an end-to-end check. See `docs/TESTING.md` for the checklist.
